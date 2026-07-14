package com.victorio.createkineticwaypoints.content.network;

import net.minecraft.util.StringRepresentable;

public enum WaypointVisibility implements StringRepresentable {
    PERSONAL("personal"),
    SHARED("shared"),
    GLOBAL("global");

    private final String name;

    WaypointVisibility(String name) {
        this.name = name;
    }

    public static WaypointVisibility byName(String name) {
        for (WaypointVisibility value : values()) {
            if (value.name.equalsIgnoreCase(name)) {
                return value;
            }
        }
        return PERSONAL;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
