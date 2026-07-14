package com.victorio.createkineticwaypoints.content.travel;

import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.network.WaypointRecord;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public final class SafeArrivalFinder {
    private SafeArrivalFinder() {
    }

    public static Optional<BlockPos> find(ServerLevel level, WaypointRecord destination) {
        Direction front = destination.facing();
        BlockPos preferred = destination.pos().relative(front);
        int radius = ModServerConfig.safeLandingSearchRadius.get();
        Optional<BlockPos> exact = safeAt(level, preferred);
        if (exact.isPresent()) {
            return exact;
        }
        for (int y = -1; y <= 2; y++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos candidate = destination.pos().offset(dx, y, dz);
                    Optional<BlockPos> safe = safeAt(level, candidate);
                    if (safe.isPresent()) {
                        return safe;
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<BlockPos> safeAt(ServerLevel level, BlockPos feet) {
        if (!level.getWorldBorder().isWithinBounds(feet)) {
            return Optional.empty();
        }
        BlockPos below = feet.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isFaceSturdy(level, below, Direction.UP)) {
            return Optional.empty();
        }
        if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()) {
            return Optional.empty();
        }
        BlockPos head = feet.above();
        if (!level.getBlockState(head).getCollisionShape(level, head).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(feet);
    }
}
