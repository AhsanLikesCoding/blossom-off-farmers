package com.blossom.flowers;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CuttingBoardBlock extends Block {
    public enum BoardItem implements StringRepresentable {
        EMPTY("empty"),
        BEEF("beef"),
        PORK("pork"),
        MUTTON("mutton"),
        CHICKEN("chicken"),
        RABBIT("rabbit");

        private final String name;

        BoardItem(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static BoardItem fromInput(ItemStack stack) {
            if (stack.is(Items.BEEF)) return BEEF;
            if (stack.is(Items.PORKCHOP)) return PORK;
            if (stack.is(Items.MUTTON)) return MUTTON;
            if (stack.is(Items.CHICKEN)) return CHICKEN;
            if (stack.is(Items.RABBIT)) return RABBIT;
            return EMPTY;
        }

        public @Nullable Item getOriginalItem() {
            return switch (this) {
                case BEEF -> Items.BEEF;
                case PORK -> Items.PORKCHOP;
                case MUTTON -> Items.MUTTON;
                case CHICKEN -> Items.CHICKEN;
                case RABBIT -> Items.RABBIT;
                case EMPTY -> null;
            };
        }

        public ItemStack getCutResult() {
            return switch (this) {
                case BEEF -> new ItemStack(BlossomofFarmers.BEEF_CUTS.get(), 2);
                case PORK -> new ItemStack(BlossomofFarmers.PORK_CUTS.get(), 2);
                case MUTTON -> new ItemStack(BlossomofFarmers.MUTTON_CUTS.get(), 2);
                case CHICKEN -> new ItemStack(BlossomofFarmers.CHICKEN_CUTS.get(), 2);
                case RABBIT -> new ItemStack(BlossomofFarmers.RABBIT_CUTS.get(), 2);
                case EMPTY -> ItemStack.EMPTY;
            };
        }
    }

    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<BoardItem> ITEM = EnumProperty.create("item", BoardItem.class);

    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 1.5, 15.0);

    public CuttingBoardBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(ITEM, BoardItem.EMPTY));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        BoardItem currentItem = state.getValue(ITEM);

        // Cut the item on the board with the Kitchen Knife
        if (stack.is(BlossomofFarmers.KITCHEN_KNIFE.get())) {
            if (currentItem != BoardItem.EMPTY) {
                if (!level.isClientSide()) {
                    ItemStack result = currentItem.getCutResult();
                    level.setBlock(pos, state.setValue(ITEM, BoardItem.EMPTY), Block.UPDATE_ALL);
                    if (!result.isEmpty()) {
                        Block.popResource(level, pos, result);
                    }
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                    level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8f, 1.35f);
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(
                                ParticleTypes.CRIT,
                                pos.getX() + 0.5,
                                pos.getY() + 0.2,
                                pos.getZ() + 0.5,
                                5,
                                0.2,
                                0.05,
                                0.2,
                                0.05
                        );
                    }
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        // Place a cuttable item on an empty cutting board
        BoardItem inputItem = BoardItem.fromInput(stack);
        if (currentItem == BoardItem.EMPTY && inputItem != BoardItem.EMPTY) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(ITEM, inputItem), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        BoardItem currentItem = state.getValue(ITEM);
        if (currentItem != BoardItem.EMPTY) {
            if (!level.isClientSide()) {
                Item original = currentItem.getOriginalItem();
                level.setBlock(pos, state.setValue(ITEM, BoardItem.EMPTY), Block.UPDATE_ALL);
                if (original != null) {
                    ItemStack returned = new ItemStack(original);
                    if (!player.getInventory().add(returned)) {
                        Block.popResource(level, pos, returned);
                    }
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6f, 1.0f);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ITEM);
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
