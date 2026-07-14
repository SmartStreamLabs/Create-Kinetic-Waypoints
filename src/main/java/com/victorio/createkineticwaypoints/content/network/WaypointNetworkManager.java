package com.victorio.createkineticwaypoints.content.network;

import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.player.PlayerWaypointData;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointStatus;
import com.victorio.createkineticwaypoints.content.travel.TravelCostCalculator;
import com.victorio.createkineticwaypoints.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class WaypointNetworkManager {
    private WaypointNetworkManager() {
    }

    public static void register(KineticWaypointBlockEntity waypoint) {
        if (!(waypoint.getLevel() instanceof ServerLevel serverLevel) || waypoint.getWaypointId() == null) {
            return;
        }
        WaypointRecord record = new WaypointRecord(
                waypoint.getWaypointId(),
                waypoint.getBlockPos(),
                serverLevel.dimension(),
                waypoint.getWaypointName(),
                waypoint.getOwner(),
                waypoint.getVisibility(),
                waypoint.getFacing(),
                waypoint.getCreatedGameTime(),
                true);
        WaypointNetworkSavedData.get(serverLevel).put(record);
    }

    public static void remove(ServerLevel level, UUID id) {
        WaypointNetworkSavedData.get(level).remove(id);
    }

    public static Optional<WaypointRecord> get(ServerLevel level, UUID id) {
        return WaypointNetworkSavedData.get(level).get(id);
    }

    public static boolean canPlayerSee(ServerPlayer player, WaypointRecord record) {
        if (!record.active()) {
            return false;
        }
        if (record.visibility() == WaypointVisibility.GLOBAL) {
            return true;
        }
        if (record.owner() != null && record.owner().equals(player.getUUID())) {
            return true;
        }
        return PlayerWaypointData.hasDiscovered(player, record.id());
    }

    public static boolean canPlayerModify(ServerPlayer player, KineticWaypointBlockEntity waypoint) {
        UUID owner = waypoint.getOwner();
        return owner == null || owner.equals(player.getUUID()) || player.hasPermissions(2);
    }

    public static boolean tryDiscover(ServerPlayer player, KineticWaypointBlockEntity waypoint) {
        if (waypoint.getWaypointId() == null) {
            return false;
        }
        boolean added = PlayerWaypointData.discover(player, waypoint.getWaypointId());
        Component message = Component.translatable(added
                ? "message.create_kinetic_waypoints.waypoint_activated"
                : "message.create_kinetic_waypoints.waypoint_already_activated", waypoint.getWaypointName());
        player.displayClientMessage(message, true);
        return added;
    }

    public static List<DestinationView> buildDestinations(ServerPlayer player, KineticWaypointBlockEntity source) {
        List<DestinationView> views = new ArrayList<>();
        ServerLevel sourceLevel = (ServerLevel) source.getLevel();
        if (sourceLevel == null) {
            return views;
        }
        for (WaypointRecord record : WaypointNetworkSavedData.get(sourceLevel).all()) {
            if (!canPlayerSee(player, record)) {
                continue;
            }
            boolean current = record.id().equals(source.getWaypointId());
            double distance = distanceBetween(sourceLevel, source.getBlockPos(), record);
            int roundedDistance = distance < 0 ? -1 : Mth.ceil(distance);
            int cost = TravelCostCalculator.cost(sourceLevel.dimension(), source.getBlockPos(), record);
            String unavailable = current ? Component.translatable("screen.create_kinetic_waypoints.current_waypoint_row").getString() : "";
            if (!current && !source.canTravelNow()) {
                unavailable = source.getStatus().translation().getString();
            } else if (!current && source.getTransitCharge() < cost) {
                unavailable = Component.translatable("screen.create_kinetic_waypoints.not_enough_charge").getString();
            }
            views.add(new DestinationView(record.id(), record.name(), record.dimension().location().toString(),
                    roundedDistance, record.visibility(), PlayerWaypointData.isFavorite(player, record.id()),
                    cost, current, unavailable));
        }
        views.sort(Comparator.comparing(DestinationView::name, String.CASE_INSENSITIVE_ORDER));
        return views;
    }

    public static Optional<KineticWaypointBlockEntity> getWaypointBlockEntity(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(ModBlocks.KINETIC_WAYPOINT.get())) {
            return Optional.empty();
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof KineticWaypointBlockEntity waypoint ? Optional.of(waypoint) : Optional.empty();
    }

    private static double distanceBetween(ServerLevel sourceLevel, BlockPos sourcePos, WaypointRecord record) {
        if (!sourceLevel.dimension().equals(record.dimension())) {
            return -1.0;
        }
        return Math.sqrt(sourcePos.distSqr(record.pos()));
    }
}
