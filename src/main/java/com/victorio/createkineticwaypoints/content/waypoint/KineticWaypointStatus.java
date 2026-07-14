package com.victorio.createkineticwaypoints.content.waypoint;

import net.minecraft.network.chat.Component;

public enum KineticWaypointStatus {
    NO_POWER("screen.create_kinetic_waypoints.no_rotational_power"),
    SPEED_TOO_LOW("screen.create_kinetic_waypoints.speed_too_low"),
    OVERSTRESSED("screen.create_kinetic_waypoints.overstressed"),
    CHARGING("screen.create_kinetic_waypoints.charging"),
    READY("screen.create_kinetic_waypoints.ready"),
    DISABLED("screen.create_kinetic_waypoints.disabled");

    private final String translationKey;

    KineticWaypointStatus(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component translation() {
        return Component.translatable(translationKey);
    }
}
