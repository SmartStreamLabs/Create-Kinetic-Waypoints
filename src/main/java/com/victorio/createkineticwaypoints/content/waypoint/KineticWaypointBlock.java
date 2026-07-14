package com.victorio.createkineticwaypoints.content.waypoint;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.victorio.createkineticwaypoints.content.network.WaypointNetworkManager;
import com.victorio.createkineticwaypoints.registry.ModBlockEntities;
import com.victorio.createkineticwaypoints.registry.ModBlocks;
import com.victorio.createkineticwaypoints.registry.ModItems;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KineticWaypointBlock extends HorizontalKineticBlock implements IBE<KineticWaypointBlockEntity> {
    private static final double[][] SHAPE_BOXES = {
            {1, 0, 1, 15, 3, 15},
            {2, 3, 2, 14, 5, 14},
            {3, 5, 3, 13, 6, 13},
            {2, 6, 2, 14, 11, 14},
            {2, 11, 2, 3.5, 16, 14},
            {12.5, 11, 2, 14, 16, 14},
            {3.5, 11, 4, 12.5, 16, 14},
            {5, 9.75, 13, 11, 10.75, 16},
            {5, 5.25, 13, 11, 6.25, 16},
            {5, 6.25, 13, 6, 9.75, 16},
            {10, 6.25, 13, 11, 9.75, 16}
    };
    private static final Map<Direction, VoxelShape> SHAPES = createShapes();

    public KineticWaypointBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(HORIZONTAL_FACING));
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPES.get(state.getValue(HORIZONTAL_FACING));
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return getShaftConnectionFace(state).getAxis();
    }

    public static Direction getShaftConnectionFace(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getOpposite();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == getShaftConnectionFace(state);
    }

    @Override
    protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
        return oldState.getBlock() == newState.getBlock()
                && oldState.getValue(HORIZONTAL_FACING) == newState.getValue(HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (!context.getLevel().getBlockState(pos.above()).canBeReplaced()) {
            Player player = context.getPlayer();
            if (player != null && !context.getLevel().isClientSide) {
                player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.not_enough_space"), true);
            }
            return null;
        }
        return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) {
            return;
        }
        BlockState upper = ModBlocks.KINETIC_WAYPOINT_UPPER.get().defaultBlockState()
                .setValue(KineticWaypointUpperBlock.FACING, state.getValue(HORIZONTAL_FACING));
        level.setBlock(pos.above(), upper, 3);
        if (level.getBlockEntity(pos) instanceof KineticWaypointBlockEntity waypoint) {
            waypoint.initialize(placer instanceof Player player ? player : null);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof BlockItem) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return asItemInteraction(useWaypoint(level, pos, player));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return useWaypoint(level, pos, player);
    }

    public static InteractionResult useWaypoint(Level level, BlockPos masterPos, Player player) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.CONSUME;
        }
        if (!(level.getBlockEntity(masterPos) instanceof KineticWaypointBlockEntity waypoint)) {
            player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.data_missing"), true);
            return InteractionResult.CONSUME;
        }
        if (waypoint.getWaypointId() == null) {
            waypoint.initialize(player);
        }
        WaypointNetworkManager.tryDiscover(serverPlayer, waypoint);
        openTransitScreen(serverPlayer, waypoint);
        return InteractionResult.CONSUME;
    }

    public static ItemInteractionResult asItemInteraction(InteractionResult result) {
        return switch (result) {
            case SUCCESS, SUCCESS_NO_ITEM_USED -> ItemInteractionResult.SUCCESS;
            case CONSUME -> ItemInteractionResult.CONSUME;
            case CONSUME_PARTIAL -> ItemInteractionResult.CONSUME_PARTIAL;
            case FAIL -> ItemInteractionResult.FAIL;
            case PASS -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        };
    }

    public static void openTransitScreen(ServerPlayer player, KineticWaypointBlockEntity waypoint) {
        player.openMenu(waypoint, buffer -> com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu.writeClientData(buffer, player, waypoint));
    }

    public static Optional<BlockPos> findMasterPos(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.KINETIC_WAYPOINT.get())) {
            return Optional.of(pos);
        }
        if (state.is(ModBlocks.KINETIC_WAYPOINT_UPPER.get())) {
            return Optional.of(pos.below());
        }
        return Optional.empty();
    }

    @Override
    public Class<KineticWaypointBlockEntity> getBlockEntityClass() {
        return KineticWaypointBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends KineticWaypointBlockEntity> getBlockEntityType() {
        return ModBlockEntities.KINETIC_WAYPOINT.get();
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HORIZONTAL_FACING, rotation.rotate(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.KINETIC_WAYPOINT.get());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock() && !level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof KineticWaypointBlockEntity waypoint && waypoint.getWaypointId() != null) {
                WaypointNetworkManager.remove((ServerLevel) level, waypoint.getWaypointId());
            }
            BlockPos upperPos = pos.above();
            if (level.getBlockState(upperPos).is(ModBlocks.KINETIC_WAYPOINT_UPPER.get())) {
                level.setBlock(upperPos, Blocks.AIR.defaultBlockState(), 35);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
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
