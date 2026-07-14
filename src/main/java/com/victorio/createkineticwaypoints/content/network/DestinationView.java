package com.victorio.createkineticwaypoints.content.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record DestinationView(UUID id, String name, String dimension, int distance, WaypointVisibility visibility,
                              boolean favorite, int cost, boolean current, String unavailableReason) {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(id);
        buffer.writeUtf(name);
        buffer.writeUtf(dimension);
        buffer.writeInt(distance);
        buffer.writeEnum(visibility);
        buffer.writeBoolean(favorite);
        buffer.writeInt(cost);
        buffer.writeBoolean(current);
        buffer.writeUtf(unavailableReason);
    }

    public static DestinationView read(FriendlyByteBuf buffer) {
        return new DestinationView(
                buffer.readUUID(),
                buffer.readUtf(80),
                buffer.readUtf(128),
                buffer.readInt(),
                buffer.readEnum(WaypointVisibility.class),
                buffer.readBoolean(),
                buffer.readInt(),
                buffer.readBoolean(),
                buffer.readUtf(160));
    }
}
