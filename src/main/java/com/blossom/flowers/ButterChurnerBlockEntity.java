package com.blossom.flowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ButterChurnerBlockEntity extends BlockEntity {
    public static final int MAX_CHURN_PROGRESS = 60; // 3 seconds of holding right-click
    public static final int MAX_BUTTERMILK_LEVEL = 3; // 3 bottles of buttermilk per batch
    private static final long ACTIVE_HOLD_WINDOW_TICKS = 6L;

    private int churnProgress = 0;
    private int buttermilkLevel = 0;
    private int spinTickCounter = 0;
    private long lastChurnGameTime = Long.MIN_VALUE;

    public ButterChurnerBlockEntity(BlockPos pos, BlockState state) {
        super(BlossomofFarmers.BUTTER_CHURNER_BE.get(), pos, state);
    }

    public void fillWithMilk(Level level, BlockPos pos, BlockState state) {
        this.churnProgress = 0;
        this.buttermilkLevel = 0;
        level.setBlock(pos, state.setValue(ButterChurnerBlock.CONTENT, ButterChurnerBlock.ChurnerContent.MILK), Block.UPDATE_ALL);
        setChanged();
    }

    public boolean hasButtermilk() {
        return this.buttermilkLevel > 0;
    }

    public void takeButtermilk(Level level, BlockPos pos, BlockState state) {
        if (this.buttermilkLevel <= 0) {
            return;
        }
        this.buttermilkLevel--;
        if (this.buttermilkLevel <= 0) {
            this.buttermilkLevel = 0;
            level.setBlock(pos, state.setValue(ButterChurnerBlock.CONTENT, ButterChurnerBlock.ChurnerContent.EMPTY), Block.UPDATE_ALL);
        }
        setChanged();
    }

    public void onChurnPulse(Level level) {
        this.lastChurnGameTime = level.getGameTime();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ButterChurnerBlockEntity churner) {
        long now = level.getGameTime();
        boolean activelyHeld = churner.lastChurnGameTime != Long.MIN_VALUE
                && (now - churner.lastChurnGameTime) <= ACTIVE_HOLD_WINDOW_TICKS;

        if (!activelyHeld) {
            return;
        }

        churner.spinTickCounter++;

        // Smoothly rotate handle every 2 ticks (8 steps = 1 full rotation every 0.8s)
        BlockState currentState = state;
        if (churner.spinTickCounter % 2 == 0) {
            int nextRot = (currentState.getValue(ButterChurnerBlock.HANDLE_ROTATION) + 1) % 8;
            currentState = currentState.setValue(ButterChurnerBlock.HANDLE_ROTATION, nextRot);
            level.setBlock(pos, currentState, Block.UPDATE_ALL);
        }

        if (currentState.getValue(ButterChurnerBlock.CONTENT) == ButterChurnerBlock.ChurnerContent.MILK) {
            churner.churnProgress++;
            churner.setChanged();

            if (churner.churnProgress % 8 == 0) {
                float pitch = 0.8f + (0.4f * churner.churnProgress / MAX_CHURN_PROGRESS);
                level.playSound(null, pos, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.45f, pitch);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.SPLASH,
                            pos.getX() + 0.5,
                            pos.getY() + 0.9,
                            pos.getZ() + 0.5,
                            3,
                            0.18,
                            0.05,
                            0.18,
                            0.02
                    );
                }
            }

            if (churner.churnProgress >= MAX_CHURN_PROGRESS) {
                churner.churnProgress = 0;
                churner.buttermilkLevel = MAX_BUTTERMILK_LEVEL;
                churner.lastChurnGameTime = Long.MIN_VALUE;

                BlockState finishedState = currentState.setValue(
                        ButterChurnerBlock.CONTENT,
                        ButterChurnerBlock.ChurnerContent.BUTTERMILK
                );
                level.setBlock(pos, finishedState, Block.UPDATE_ALL);

                // Drop freshly churned butter on top of the churner
                Block.popResource(level, pos.above(), new ItemStack(BlossomofFarmers.BUTTER.get()));
                level.playSound(null, pos, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.BLOCKS, 0.8f, 1.2f);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.1f);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.HAPPY_VILLAGER,
                            pos.getX() + 0.5,
                            pos.getY() + 1.05,
                            pos.getZ() + 0.5,
                            6,
                            0.25,
                            0.15,
                            0.25,
                            0.0
                    );
                }
                churner.setChanged();
            }
        } else if (churner.spinTickCounter % 10 == 0) {
            level.playSound(null, pos, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.3f, 1.2f);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("ChurnProgress", this.churnProgress);
        output.putInt("ButtermilkLevel", this.buttermilkLevel);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.churnProgress = input.getIntOr("ChurnProgress", 0);
        this.buttermilkLevel = input.getIntOr("ButtermilkLevel", 0);
    }
}
