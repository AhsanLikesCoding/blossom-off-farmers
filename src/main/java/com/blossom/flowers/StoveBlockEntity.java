package com.blossom.flowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class StoveBlockEntity extends BlockEntity {
    public static final int SLOT_COUNT = 6;
    private static final int MAX_COOK_TICKS = 200; // 10 seconds max per item

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final int[] cookingProgress = new int[SLOT_COUNT];
    private final int[] cookingTime = new int[SLOT_COUNT];

    private final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> quickCheck =
            RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);

    public StoveBlockEntity(BlockPos pos, BlockState state) {
        super(BlossomofFarmers.STOVE_BE.get(), pos, state);
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    public boolean tryAddItem(ServerLevel level, ItemStack stack, boolean creative) {
        if (stack.isEmpty()) {
            return false;
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        var recipeOpt = quickCheck.getRecipeFor(input, level);
        if (recipeOpt.isEmpty()) {
            return false;
        }

        int cookDuration = Math.min(recipeOpt.get().value().cookingTime(), MAX_COOK_TICKS);
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, stack.copyWithCount(1));
                if (!creative) {
                    stack.shrink(1);
                }
                cookingProgress[i] = 0;
                cookingTime[i] = Math.max(40, cookDuration);
                setChanged();
                return true;
            }
        }
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StoveBlockEntity stove) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!state.getValue(StoveBlock.LIT)) {
            return;
        }

        boolean changed = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = stove.items.get(i);
            if (stack.isEmpty()) {
                continue;
            }

            stove.cookingProgress[i]++;
            changed = true;

            if (stove.cookingProgress[i] % 12 == 0) {
                double ox = 0.25 + (i % 3) * 0.25;
                double oz = 0.35 + (i / 3) * 0.3;
                serverLevel.sendParticles(
                        ParticleTypes.SMOKE,
                        pos.getX() + ox,
                        pos.getY() + 1.05,
                        pos.getZ() + oz,
                        1,
                        0.03,
                        0.02,
                        0.03,
                        0.01
                );
            }

            if (stove.cookingProgress[i] >= stove.cookingTime[i]) {
                SingleRecipeInput input = new SingleRecipeInput(stack);
                ItemStack result = stove.quickCheck.getRecipeFor(input, serverLevel)
                        .map(RecipeHolder::value)
                        .map(recipe -> recipe.assemble(input))
                        .orElse(stack.copy());

                stove.items.set(i, ItemStack.EMPTY);
                stove.cookingProgress[i] = 0;
                stove.cookingTime[i] = 0;

                Block.popResource(level, pos.above(), result);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5f, 1.2f);
            }
        }

        if (changed) {
            stove.setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putIntArray("CookingProgress", cookingProgress);
        output.putIntArray("CookingTime", cookingTime);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, items);
        input.getIntArray("CookingProgress").ifPresent(arr ->
                System.arraycopy(arr, 0, cookingProgress, 0, Math.min(arr.length, SLOT_COUNT)));
        input.getIntArray("CookingTime").ifPresent(arr ->
                System.arraycopy(arr, 0, cookingTime, 0, Math.min(arr.length, SLOT_COUNT)));
    }
}
