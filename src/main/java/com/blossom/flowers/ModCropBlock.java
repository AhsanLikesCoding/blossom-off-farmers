package com.blossom.flowers;

import java.util.function.Supplier;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModCropBlock extends CropBlock {
    private final Supplier<? extends ItemLike> seedSupplier;

    public ModCropBlock(BlockBehaviour.Properties properties, Supplier<? extends ItemLike> seedSupplier) {
        super(properties);
        this.seedSupplier = seedSupplier;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return this.seedSupplier.get();
    }
}
