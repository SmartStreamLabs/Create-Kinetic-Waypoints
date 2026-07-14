package com.victorio.createkineticwaypoints.content.travel;

import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.network.WaypointRecord;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public final class TravelCostCalculator {
    private TravelCostCalculator() {
    }

    public static int cost(ResourceKey<Level> sourceDimension, BlockPos sourcePos, WaypointRecord destination) {
        int cost;
        if (!sourceDimension.equals(destination.dimension())) {
            cost = ModServerConfig.baseCrossDimensionCost.get();
        } else {
            double distance = Math.sqrt(sourcePos.distSqr(destination.pos()));
            cost = ModServerConfig.baseSameDimensionCost.get() + Mth.ceil(distance * ModServerConfig.costPerBlock.get());
        }
        cost = Math.max(ModServerConfig.minimumTravelCost.get(), cost);
        int max = ModServerConfig.maximumTravelCost.get();
        return max > 0 ? Math.min(max, cost) : cost;
    }
}
