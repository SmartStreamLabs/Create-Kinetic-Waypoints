package com.victorio.createkineticwaypoints.content.travel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class PlayerTeleportHandler {
    private static final int TELEPORT_PARTICLE_COUNT = 64;
    private static final double PARTICLE_HORIZONTAL_SPREAD = 0.45;
    private static final double PARTICLE_VERTICAL_SPREAD = 0.9;
    private static final double PARTICLE_SPEED = 0.12;

    private PlayerTeleportHandler() {
    }

    public static void teleport(ServerPlayer player, ServerLevel destinationLevel, BlockPos arrival, float yaw) {
        ServerLevel sourceLevel = player.serverLevel();
        spawnTeleportEffects(sourceLevel, player.getX(), player.getY() + 1.0, player.getZ(), 0.95f);
        double x = arrival.getX() + 0.5;
        double y = arrival.getY();
        double z = arrival.getZ() + 0.5;
        player.teleportTo(destinationLevel, x, y, z, yaw, player.getXRot());
        player.setDeltaMovement(Vec3.ZERO);
        player.fallDistance = 0.0f;
        player.resetFallDistance();
        spawnTeleportEffects(destinationLevel, x, y + 1.0, z, 1.05f);
    }

    private static void spawnTeleportEffects(ServerLevel level, double x, double y, double z, float pitch) {
        level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, pitch);
        level.sendParticles(ParticleTypes.PORTAL, x, y, z, TELEPORT_PARTICLE_COUNT,
                PARTICLE_HORIZONTAL_SPREAD, PARTICLE_VERTICAL_SPREAD, PARTICLE_HORIZONTAL_SPREAD, PARTICLE_SPEED);
    }
}
