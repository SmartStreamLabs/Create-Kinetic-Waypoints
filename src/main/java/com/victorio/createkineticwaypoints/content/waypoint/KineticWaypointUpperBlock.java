package com.victorio.createkineticwaypoints.content.waypoint;

import com.victorio.createkineticwaypoints.registry.ModBlocks;
import com.victorio.createkineticwaypoints.registry.ModItems;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KineticWaypointUpperBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final double[][] SHAPE_BOXES = {
            {2, 0, 2, 3.5, 9, 14},
            {12.5, 0, 2, 14, 9, 14},
            {3.5, 0, 4, 12.5, 9, 14},
            {2, 9, 2, 14, 12, 14},
            {1, 12, 1, 15, 14, 15},
            {2, 14, 2, 14, 15, 14},
            {5, 15, 5, 11, 16, 11}
    };
    private static final Map<Direction, VoxelShape> SHAPES = createShapes();

    public KineticWaypointUpperBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return KineticWaypointBlock.asItemInteraction(openLower(level, pos, player));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return openLower(level, pos, player);
    }

    private InteractionResult openLower(Level level, BlockPos pos, Player player) {
        BlockPos lower = pos.below();
        if (!level.getBlockState(lower).is(ModBlocks.KINETIC_WAYPOINT.get())) {
            return InteractionResult.PASS;
        }
        return KineticWaypointBlock.useWaypoint(level, lower, player);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            BlockPos lower = pos.below();
            if (level.getBlockState(lower).is(ModBlocks.KINETIC_WAYPOINT.get())) {
                level.destroyBlock(lower, !player.isCreative(), player);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock() && !level.isClientSide) {
            BlockPos lower = pos.below();
            if (level.getBlockState(lower).is(ModBlocks.KINETIC_WAYPOINT.get())) {
                level.destroyBlock(lower, true);
            } else if (newState.isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 35);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.KINETIC_WAYPOINT.get());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    private static Map<Direction, VoxelShape> createShapes() {
        EnumMap<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        for (Direction facing : new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            VoxelShape shape = Shapes.empty();
            for (double[] box : SHAPE_BOXES) {
                shape = Shapes.or(shape, rotateBox(box, facing));
            }
            shapes.put(facing, shape.optimize());
        }
        return shapes;
    }

    private static VoxelShape rotateBox(double[] box, Direction facing) {
        double minX = box[0];
        double minY = box[1];
        double minZ = box[2];
        double maxX = box[3];
        double maxY = box[4];
        double maxZ = box[5];

        for (int i = 0; i < clockwiseTurnsFromNorth(facing); i++) {
            double oldMinX = minX;
            double oldMinZ = minZ;
            double oldMaxX = maxX;
            double oldMaxZ = maxZ;
            minX = 16 - oldMaxZ;
            minZ = oldMinX;
            maxX = 16 - oldMinZ;
            maxZ = oldMaxX;
        }

        return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static int clockwiseTurnsFromNorth(Direction facing) {
        return switch (facing) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
    }
}
