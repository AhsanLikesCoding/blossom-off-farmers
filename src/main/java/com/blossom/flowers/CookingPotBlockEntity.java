package com.blossom.flowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CookingPotBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer, ContainerData {
    public static final int INPUT_COUNT = 6;
    public static final int OUTPUT_SLOT = 6;
    public static final int TOTAL_SLOTS = 7;
    public static final int MAX_COOK_TIME = 120; // 6 seconds

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int cookTime = 0;
    private int heated = 0;

    public CookingPotBlockEntity(BlockPos pos, BlockState state) {
        super(BlossomofFarmers.COOKING_POT_BE.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.blossomoffarmers.cooking_pot");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CookingPotMenu(containerId, inventory, this);
    }

    public static boolean isHeatSource(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE) || below.is(Blocks.MAGMA_BLOCK)) {
            return true;
        }
        if ((below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE))
                && below.hasProperty(CampfireBlock.LIT)
                && below.getValue(CampfireBlock.LIT)) {
            return true;
        }
        if (below.hasProperty(BlockStateProperties.LIT) && below.getValue(BlockStateProperties.LIT)) {
            return true;
        }
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity pot) {
        boolean isHeated = isHeatSource(level, pos);
        pot.heated = isHeated ? 1 : 0;

        ItemStack recipeResult = pot.matchRecipe();
        boolean canCook = isHeated && !recipeResult.isEmpty() && pot.canInsertOutput(recipeResult);
        boolean changed = false;

        if (canCook) {
            pot.cookTime++;
            changed = true;

            if (pot.cookTime % 15 == 0 && level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        pos.getX() + 0.5,
                        pos.getY() + 0.7,
                        pos.getZ() + 0.5,
                        1,
                        0.12,
                        0.05,
                        0.12,
                        0.01
                );
            }
            if (pot.cookTime % 25 == 0) {
                level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.5f, 1.0f);
            }

            if (pot.cookTime >= MAX_COOK_TIME) {
                pot.cookTime = 0;
                pot.finishCooking(recipeResult);
                level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.3f, 1.4f);
            }
        } else if (pot.cookTime > 0) {
            pot.cookTime = Math.max(0, pot.cookTime - 2);
            changed = true;
        }

        boolean shouldShowCooking = canCook;
        if (state.getValue(CookingPotBlock.COOKING) != shouldShowCooking) {
            level.setBlock(pos, state.setValue(CookingPotBlock.COOKING, shouldShowCooking), Block.UPDATE_ALL);
            changed = true;
        }

        if (changed) {
            pot.setChanged();
        }
    }

    /**
     * Checks the 6 input slots for supported Cooking Pot recipes.
     * Currently supports:
     * - Spinach Beef Soup: Spinach + Beef Cuts (or Raw Beef) + Bowl
     */
    private ItemStack matchRecipe() {
        int spinachSlot = -1;
        int beefSlot = -1;
        int bowlSlot = -1;

        for (int i = 0; i < INPUT_COUNT; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;

            if (spinachSlot == -1 && stack.is(BlossomofFarmers.SPINACH.get())) {
                spinachSlot = i;
            } else if (beefSlot == -1 && (stack.is(BlossomofFarmers.BEEF_CUTS.get()) || stack.is(Items.BEEF))) {
                beefSlot = i;
            } else if (bowlSlot == -1 && stack.is(Items.BOWL)) {
                bowlSlot = i;
            } else {
                // Unrecognized or extra ingredient in another slot
                return ItemStack.EMPTY;
            }
        }

        if (spinachSlot != -1 && beefSlot != -1 && bowlSlot != -1) {
            return new ItemStack(BlossomofFarmers.SPINACH_BEEF_SOUP.get());
        }

        return ItemStack.EMPTY;
    }

    private boolean canInsertOutput(ItemStack result) {
        ItemStack output = items.get(OUTPUT_SLOT);
        if (output.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void finishCooking(ItemStack result) {
        ItemStack output = items.get(OUTPUT_SLOT);
        if (output.isEmpty()) {
            items.set(OUTPUT_SLOT, result.copy());
        } else {
            output.grow(result.getCount());
        }

        for (int i = 0; i < INPUT_COUNT; i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                stack.shrink(1);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt("CookTime", this.cookTime);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, items);
        this.cookTime = input.getIntOr("CookTime", 0);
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
    public int[] getSlotsForFace(Direction side) {
        return switch (side) {
            case DOWN -> new int[]{OUTPUT_SLOT};
            default -> new int[]{0, 1, 2, 3, 4, 5};
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot != OUTPUT_SLOT;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return slot == OUTPUT_SLOT;
    }

    @Override
    public int getCount() {
        return 2;
    }

    @Override
    public int get(int index) {
        return switch (index) {
            case 0 -> cookTime;
            case 1 -> heated;
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        switch (index) {
            case 0 -> cookTime = value;
            case 1 -> heated = value;
        }
    }
}
