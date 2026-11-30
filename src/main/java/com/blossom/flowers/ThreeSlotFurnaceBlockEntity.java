package com.blossom.flowers;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

public class ThreeSlotFurnaceBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer, ContainerData {
    public static final int INPUT_COUNT = 3;
    public static final int FUEL_SLOT = 3;
    public static final int OUTPUT_SLOT = 4;

    private final NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int burnTime;
    private int burnDuration;
    private int cookTime;

    private final RecipeManager.CachedCheck<SingleRecipeInput, SmokingRecipe> quickCheck =
            RecipeManager.createCheck(RecipeType.SMOKING);

    public ThreeSlotFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(BlossomofFarmers.THREE_SLOT_FURNACE_BE.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.blossomoffarmers.three_slot_furnace");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ThreeSlotFurnaceMenu(containerId, inventory, this);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThreeSlotFurnaceBlockEntity blockEntity) {
        boolean changed = false;

        if (blockEntity.burnTime > 0) {
            blockEntity.burnTime--;
            changed = true;
        }

        if (blockEntity.burnTime <= 0 && blockEntity.canProcess(level) && level instanceof ServerLevel serverLevel) {
            ItemStack fuel = blockEntity.items.get(FUEL_SLOT);
            int duration = blockEntity.getBurnDuration(serverLevel, fuel);
            if (duration > 0) {
                blockEntity.burnDuration = duration;
                blockEntity.burnTime = duration;
                var remainder = fuel.getCraftingRemainder();
                fuel.shrink(1);
                if (fuel.isEmpty() && remainder != null) {
                    blockEntity.items.set(FUEL_SLOT, remainder.create());
                }
                changed = true;
            }
        }

        if (blockEntity.burnTime > 0 && blockEntity.canProcess(level)) {
            blockEntity.cookTime++;
            if (blockEntity.cookTime >= 100) {
                blockEntity.cookTime = 0;
                blockEntity.process(level);
                changed = true;
            }
        } else if (blockEntity.cookTime > 0) {
            blockEntity.cookTime = Math.max(0, blockEntity.cookTime - 2);
            changed = true;
        }

        if (changed) {
            blockEntity.setChanged();
        }
    }

    private boolean canProcess(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) return false;

        ItemStack beefMinceRecipeResult = getBeefMinceRecipeResult();
        if (!beefMinceRecipeResult.isEmpty()) {
            ItemStack output = items.get(OUTPUT_SLOT);
            if (output.isEmpty()) return true;
            return ItemStack.isSameItemSameComponents(output, beefMinceRecipeResult)
                    && output.getCount() < output.getMaxStackSize();
        }

        for (int slot = 0; slot < INPUT_COUNT; slot++) {
            if (items.get(slot).isEmpty()) return false;
        }

        ItemStack firstResult = getSmeltResult(serverLevel, 0);
        if (firstResult.isEmpty()) return false;

        for (int slot = 1; slot < INPUT_COUNT; slot++) {
            ItemStack result = getSmeltResult(serverLevel, slot);
            if (result.isEmpty() || !ItemStack.isSameItemSameComponents(firstResult, result)) return false;
        }

        ItemStack output = items.get(OUTPUT_SLOT);
        if (output.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(output, firstResult)
                && output.getCount() + INPUT_COUNT <= output.getMaxStackSize();
    }

    private ItemStack getSmeltResult(ServerLevel level, int slot) {
        ItemStack ingredient = items.get(slot);
        if (ingredient.isEmpty()) return ItemStack.EMPTY;

        SingleRecipeInput input = new SingleRecipeInput(ingredient);
        return quickCheck.getRecipeFor(input, level)
                .map(holder -> holder.value())
                .map(recipe -> recipe.assemble(input))
                .orElse(ItemStack.EMPTY);
    }

    private void process(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        ItemStack beefMinceRecipeResult = getBeefMinceRecipeResult();
        if (!beefMinceRecipeResult.isEmpty()) {
            ItemStack output = items.get(OUTPUT_SLOT);
            if (output.isEmpty()) {
                items.set(OUTPUT_SLOT, beefMinceRecipeResult.copy());
            } else {
                output.grow(1);
            }

            for (int slot = 0; slot < INPUT_COUNT; slot++) {
                items.get(slot).shrink(1);
            }
            return;
        }

        ItemStack result = getSmeltResult(serverLevel, 0);
        if (result.isEmpty()) return;

        ItemStack output = items.get(OUTPUT_SLOT);
        if (output.isEmpty()) {
            items.set(OUTPUT_SLOT, result.copyWithCount(INPUT_COUNT));
        } else {
            output.grow(INPUT_COUNT);
        }

        for (int slot = 0; slot < INPUT_COUNT; slot++) {
            items.get(slot).shrink(1);
        }
    }

    private ItemStack getBeefMinceRecipeResult() {
        boolean hasRawNaan = false;
        boolean hasBeefMince = false;
        boolean hasButter = false;

        for (int slot = 0; slot < INPUT_COUNT; slot++) {
            ItemStack stack = items.get(slot);
            if (stack.is(BlossomofFarmers.RAW_NAAN.get())) hasRawNaan = true;
            else if (stack.is(BlossomofFarmers.BEEF_MINCE.get())) hasBeefMince = true;
            else if (stack.is(BlossomofFarmers.BUTTER.get())) hasButter = true;
            else return ItemStack.EMPTY;
        }

        if (hasRawNaan && hasBeefMince && hasButter) {
            return new ItemStack(BlossomofFarmers.BEEF_MINCE_NAAN.get());
        }
        return ItemStack.EMPTY;
    }

    private int getBurnDuration(ServerLevel level, ItemStack fuel) {
        if (fuel.isEmpty()) {
            return 0;
        }
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
                .withParameter(LootContextParams.BLOCK_ENTITY, this)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
                .withParameter(LootContextParams.CONTAINER, this)
                .create(LootContextParamSets.CONTAINER_PROCESS);
        LootContext context = new LootContext.Builder(params).create(Optional.empty());
        return ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }

    public int getBurnTime() { return burnTime; }
    public int getBurnDuration() { return burnDuration; }
    public int getCookTime() { return cookTime; }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("BurnTime", burnTime);
        output.putInt("BurnDuration", burnDuration);
        output.putInt("CookTime", cookTime);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, items);
        burnTime = input.getIntOr("BurnTime", 0);
        burnDuration = input.getIntOr("BurnDuration", 0);
        cookTime = input.getIntOr("CookTime", 0);
    }

    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { for (ItemStack item : items) if (!item.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { ItemStack removed = ContainerHelper.removeItem(items, slot, amount); if (!removed.isEmpty()) setChanged(); return removed; }
    @Override public ItemStack removeItemNoUpdate(int slot) { ItemStack taken = ContainerHelper.takeItem(items, slot); if (!taken.isEmpty()) setChanged(); return taken; }
    @Override public void setItem(int slot, ItemStack stack) { items.set(slot, stack); setChanged(); }
    @Override public boolean stillValid(Player player) { return BlockPos.containing(player.position()).distSqr(worldPosition) <= 64.0; }
    @Override public void clearContent() { items.clear(); setChanged(); }

    @Override
    public int[] getSlotsForFace(net.minecraft.core.Direction side) {
        return switch (side) {
            case DOWN -> new int[]{OUTPUT_SLOT};
            default -> new int[]{0, 1, 2, FUEL_SLOT};
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, net.minecraft.core.Direction direction) {
        return slot != OUTPUT_SLOT;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, net.minecraft.core.Direction direction) {
        return slot == OUTPUT_SLOT;
    }

    @Override
    public int getCount() {
        return 3;
    }

    @Override
    public int get(int index) {
        return switch (index) {
            case 0 -> burnTime;
            case 1 -> burnDuration;
            case 2 -> cookTime;
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        switch (index) {
            case 0 -> burnTime = value;
            case 1 -> burnDuration = value;
            case 2 -> cookTime = value;
        }
    }
}
