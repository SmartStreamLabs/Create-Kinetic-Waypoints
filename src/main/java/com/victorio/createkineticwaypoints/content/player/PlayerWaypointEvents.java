package com.victorio.createkineticwaypoints.content.player;

import com.victorio.createkineticwaypoints.config.ModServerConfig;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;

public final class PlayerWaypointEvents {
    private PlayerWaypointEvents() {
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        if (!ModServerConfig.preserveDiscoveriesAfterDeath.get()) {
            return;
        }
        PlayerWaypointData.replaceRoot(event.getEntity(), PlayerWaypointData.copyRoot(event.getOriginal()));
    }
}
