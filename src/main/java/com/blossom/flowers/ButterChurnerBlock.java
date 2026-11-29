package com.blossom.flowers;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ButterChurnerBlock extends BaseEntityBlock {
    public enum ChurnerContent implements StringRepresentable {
        EMPTY("empty"),
        MILK("milk"),
        BUTTERMILK("buttermilk");

        private final String name;

        ChurnerContent(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final EnumProperty<ChurnerContent> CONTENT = EnumProperty.create("content", ChurnerContent.class);
    public static final IntegerProperty HANDLE_ROTATION = IntegerProperty.create("handle_rotation", 0, 7);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0),
            Block.box(6.0, 13.0, 6.0, 10.0, 16.0, 10.0)
    );

    public ButterChurnerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(CONTENT, ChurnerContent.EMPTY)
                .setValue(HANDLE_ROTATION, 0));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ButterChurnerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, BlossomofFarmers.BUTTER_CHURNER_BE.get(), ButterChurnerBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ButterChurnerBlockEntity churner)) {
            return InteractionResult.PASS;
        }

        ChurnerContent content = state.getValue(CONTENT);

        // Fill empty churner with a Milk Bucket
        if (stack.is(Items.MILK_BUCKET)) {
            if (content == ChurnerContent.EMPTY) {
                if (!level.isClientSide()) {
                    churner.fillWithMilk(level, pos, state);
                    if (!player.getAbilities().instabuild) {
                        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                    }
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        // Collect remaining buttermilk with a Glass Bottle
        if (stack.is(Items.GLASS_BOTTLE)) {
            if (content == ChurnerContent.BUTTERMILK && churner.hasButtermilk()) {
                if (!level.isClientSide()) {
                    churner.takeButtermilk(level, pos, state);
                    ItemStack filled = new ItemStack(BlossomofFarmers.BUTTERMILK_BOTTLE.get());
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
                    level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        // Clicking and holding with any other item still churns / spins the handle
        if (!level.isClientSide()) {
            churner.onChurnPulse(level);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof ButterChurnerBlockEntity churner) {
            if (!level.isClientSide()) {
                churner.onChurnPulse(level);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONTENT, HANDLE_ROTATION);
    }
}
