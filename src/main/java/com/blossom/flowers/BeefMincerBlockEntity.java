package com.blossom.flowers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BeefMincerBlockEntity extends BlockEntity {
    public static final int MAX_MINCE_PROGRESS = 40; // 2 seconds to mince

    private int minceProgress = 0;

    public BeefMincerBlockEntity(BlockPos pos, BlockState state) {
        super(BlossomofFarmers.BEEF_MINCER_BE.get(), pos, state);
    }

    public void insertMeat(Level level, BlockPos pos, BlockState state, BeefMincerBlock.MeatType meatType) {
        this.minceProgress = 0;
        level.setBlock(pos, state.setValue(BeefMincerBlock.MEAT, meatType), Block.UPDATE_ALL);
        setChanged();
    }

    public void boostProgress() {
        this.minceProgress = Math.min(MAX_MINCE_PROGRESS - 1, this.minceProgress + 4);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BeefMincerBlockEntity mincer) {
        BeefMincerBlock.MeatType meat = state.getValue(BeefMincerBlock.MEAT);
        if (meat == BeefMincerBlock.MeatType.EMPTY) {
            return;
        }

        mincer.minceProgress++;
        mincer.setChanged();

        BlockState currentState = state;
        // Rotate crank every 3 ticks while mincing
        if (mincer.minceProgress % 3 == 0) {
            int nextCrank = (currentState.getValue(BeefMincerBlock.CRANK) + 1) % 4;
            currentState = currentState.setValue(BeefMincerBlock.CRANK, nextCrank);
            level.setBlock(pos, currentState, Block.UPDATE_ALL);
        }

        if (mincer.minceProgress % 8 == 0) {
            float pitch = 0.85f + (0.35f * mincer.minceProgress / MAX_MINCE_PROGRESS);
            level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.35f, pitch);
            if (level instanceof ServerLevel serverLevel) {
                Direction facing = currentState.getValue(BeefMincerBlock.FACING);
                serverLevel.sendParticles(
                        ParticleTypes.CRIT,
                        pos.getX() + 0.5 + facing.getStepX() * 0.4,
                        pos.getY() + 0.45,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.4,
                        2,
                        0.08,
                        0.08,
                        0.08,
                        0.02
                );
            }
        }

        if (mincer.minceProgress >= MAX_MINCE_PROGRESS) {
            mincer.minceProgress = 0;
            Item outputItem = meat.getMinceOutput();

            BlockState emptyState = currentState.setValue(BeefMincerBlock.MEAT, BeefMincerBlock.MeatType.EMPTY);
            level.setBlock(pos, emptyState, Block.UPDATE_ALL);

            if (outputItem != null) {
                Direction facing = currentState.getValue(BeefMincerBlock.FACING);
                double dropX = pos.getX() + 0.5 + facing.getStepX() * 0.6;
                double dropY = pos.getY() + 0.45;
                double dropZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.6;
                ItemEntity dropped = new ItemEntity(level, dropX, dropY, dropZ, new ItemStack(outputItem));
                dropped.setDeltaMovement(facing.getStepX() * 0.12, 0.15, facing.getStepZ() * 0.12);
                level.addFreshEntity(dropped);
            }

            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.7f, 1.15f);
            mincer.setChanged();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("MinceProgress", this.minceProgress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.minceProgress = input.getIntOr("MinceProgress", 0);
    }
}
