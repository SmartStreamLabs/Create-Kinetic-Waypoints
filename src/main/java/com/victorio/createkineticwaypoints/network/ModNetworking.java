package com.victorio.createkineticwaypoints.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private ModNetworking() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(RequestTravelPacket.TYPE, RequestTravelPacket.STREAM_CODEC, RequestTravelPacket::handle);
        registrar.playToServer(OpenConfigPacket.TYPE, OpenConfigPacket.STREAM_CODEC, OpenConfigPacket::handle);
        registrar.playToServer(RenameWaypointPacket.TYPE, RenameWaypointPacket.STREAM_CODEC, RenameWaypointPacket::handle);
        registrar.playToServer(ChangeVisibilityPacket.TYPE, ChangeVisibilityPacket.STREAM_CODEC, ChangeVisibilityPacket::handle);
        registrar.playToServer(ToggleFavoritePacket.TYPE, ToggleFavoritePacket.STREAM_CODEC, ToggleFavoritePacket::handle);
    }
}
