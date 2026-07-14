package com.victorio.createkineticwaypoints.content.travel;

import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.network.WaypointNetworkManager;
import com.victorio.createkineticwaypoints.content.network.WaypointRecord;
import com.victorio.createkineticwaypoints.content.player.PlayerWaypointData;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import com.victorio.createkineticwaypoints.registry.ModBlocks;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public final class TravelValidator {
    private TravelValidator() {
    }

    public static void tryTravel(ServerPlayer player, BlockPos sourcePos, UUID destinationId) {
        if (!(player.level() instanceof ServerLevel sourceLevel)) {
            return;
        }
        Optional<KineticWaypointBlockEntity> sourceOptional = WaypointNetworkManager.getWaypointBlockEntity(sourceLevel, sourcePos);
        if (sourceOptional.isEmpty()) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.source_missing");
            return;
        }
        KineticWaypointBlockEntity source = sourceOptional.get();
        if (source.getWaypointId() == null || source.getWaypointId().equals(destinationId)) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.current_waypoint");
            return;
        }
        if (player.distanceToSqr(sourcePos.getX() + 0.5, sourcePos.getY() + 0.5, sourcePos.getZ() + 0.5) > 64.0) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.too_far_from_source");
            return;
        }
        if (player.isPassenger() || player.isSleeping() || player.isDeadOrDying() || (player.isSpectator() && !player.hasPermissions(2))) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.invalid_player_state");
            return;
        }
        if (!source.canTravelNow()) {
            player.displayClientMessage(source.getStatus().translation(), true);
            return;
        }
        Optional<WaypointRecord> destinationOptional = WaypointNetworkManager.get(sourceLevel, destinationId);
        if (destinationOptional.isEmpty()) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.destination_missing");
            return;
        }
        WaypointRecord destination = destinationOptional.get();
        if (!WaypointNetworkManager.canPlayerSee(player, destination)) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.permission_denied");
            return;
        }
        if (!sourceLevel.dimension().equals(destination.dimension()) && !ModServerConfig.enableCrossDimensionTravel.get()) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.cross_dimension_disabled");
            return;
        }
        if (sourceLevel.dimension().equals(destination.dimension()) && ModServerConfig.maximumTravelDistance.get() > 0) {
            double distance = Math.sqrt(sourcePos.distSqr(destination.pos()));
            if (distance > ModServerConfig.maximumTravelDistance.get()) {
                fail(player, "message.create_kinetic_waypoints.travel_failed.too_far");
                return;
            }
        }
        int cost = TravelCostCalculator.cost(sourceLevel.dimension(), sourcePos, destination);
        if (source.getTransitCharge() < cost) {
            player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.travel_failed.not_enough_charge", cost, source.getRoundedTransitCharge()), true);
            return;
        }

        MinecraftServer server = sourceLevel.getServer();
        ServerLevel destinationLevel = server.getLevel(destination.dimension());
        if (destinationLevel == null) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.destination_missing");
            return;
        }

        destinationLevel.getChunk(destination.pos().getX() >> 4, destination.pos().getZ() >> 4);
        if (!destinationLevel.getBlockState(destination.pos()).is(ModBlocks.KINETIC_WAYPOINT.get())) {
            WaypointNetworkManager.remove(sourceLevel, destination.id());
            fail(player, "message.create_kinetic_waypoints.travel_failed.destination_missing");
            return;
        }
        if (ModServerConfig.requireDestinationPower.get()) {
            Optional<KineticWaypointBlockEntity> destinationBe = WaypointNetworkManager.getWaypointBlockEntity(destinationLevel, destination.pos());
            if (destinationBe.isEmpty() || !destinationBe.get().canTravelNow()) {
                fail(player, "message.create_kinetic_waypoints.travel_failed.destination_unpowered");
                return;
            }
        }
        Optional<BlockPos> arrival = SafeArrivalFinder.find(destinationLevel, destination);
        if (arrival.isEmpty()) {
            fail(player, "message.create_kinetic_waypoints.travel_failed.no_safe_arrival");
            return;
        }
        destinationLevel.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.POST_TELEPORT,
                new ChunkPos(arrival.get()), 1, player.getId());
        if (!source.deductTransitCharge(cost)) {
            player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.travel_failed.not_enough_charge", cost, source.getRoundedTransitCharge()), true);
            return;
        }
        source.setCooldown(ModServerConfig.cooldownTicks.get());
        PlayerWaypointData.discover(player, destination.id());
        PlayerTeleportHandler.teleport(player, destinationLevel, arrival.get(), destination.facing().toYRot());
        player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.travel_success", destination.name(), cost), true);
    }

    private static void fail(ServerPlayer player, String translationKey) {
        player.displayClientMessage(Component.translatable(translationKey), true);
    }
}
