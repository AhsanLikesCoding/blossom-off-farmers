package com.blossom.flowers;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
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

public class BeefMincerBlock extends BaseEntityBlock {
    public enum MeatType implements StringRepresentable {
        EMPTY("empty"),
        BEEF("beef"),
        MUTTON("mutton"),
        PORK("pork");

        private final String name;

        MeatType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static MeatType fromInput(ItemStack stack) {
            if (stack.is(Items.BEEF)) return BEEF;
            if (stack.is(Items.MUTTON)) return MUTTON;
            if (stack.is(Items.PORKCHOP)) return PORK;
            return EMPTY;
        }

        public @Nullable Item getMinceOutput() {
            return switch (this) {
                case BEEF -> BlossomofFarmers.BEEF_MINCE.get();
                case MUTTON -> BlossomofFarmers.MUTTON_MINCE.get();
                case PORK -> BlossomofFarmers.PORK_MINCE.get();
                case EMPTY -> null;
            };
        }
    }

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<MeatType> MEAT = EnumProperty.create("meat", MeatType.class);
    public static final IntegerProperty CRANK = IntegerProperty.create("crank", 0, 3);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
            Block.box(4.0, 3.0, 3.0, 12.0, 11.0, 13.0),
            Block.box(4.0, 11.0, 4.0, 12.0, 15.0, 12.0)
    );

    public BeefMincerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(MEAT, MeatType.EMPTY)
                .setValue(CRANK, 0));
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
        return new BeefMincerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, BlossomofFarmers.BEEF_MINCER_BE.get(), BeefMincerBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof BeefMincerBlockEntity mincer)) {
            return InteractionResult.PASS;
        }

        MeatType currentMeat = state.getValue(MEAT);
        MeatType inputMeat = MeatType.fromInput(stack);

        if (currentMeat == MeatType.EMPTY && inputMeat != MeatType.EMPTY) {
            if (!level.isClientSide()) {
                mincer.insertMeat(level, pos, state, inputMeat);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.9f, 0.95f);
            }
            return InteractionResult.SUCCESS;
        }

        if (currentMeat != MeatType.EMPTY) {
            if (!level.isClientSide()) {
                mincer.boostProgress();
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof BeefMincerBlockEntity mincer) {
            if (state.getValue(MEAT) != MeatType.EMPTY) {
                if (!level.isClientSide()) {
                    mincer.boostProgress();
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MEAT, CRANK);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }
}
