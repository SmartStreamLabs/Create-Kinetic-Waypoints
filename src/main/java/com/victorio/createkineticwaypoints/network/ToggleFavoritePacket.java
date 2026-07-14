package com.victorio.createkineticwaypoints.network;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu;
import com.victorio.createkineticwaypoints.content.player.PlayerWaypointData;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleFavoritePacket(UUID waypointId) implements CustomPacketPayload {
    public static final Type<ToggleFavoritePacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "toggle_favorite"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleFavoritePacket> STREAM_CODEC =
            StreamCodec.ofMember(ToggleFavoritePacket::encode, ToggleFavoritePacket::decode);

    private void encode(RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(waypointId);
    }

    public static ToggleFavoritePacket decode(RegistryFriendlyByteBuf buffer) {
        return new ToggleFavoritePacket(buffer.readUUID());
    }

    public static void handle(ToggleFavoritePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player contextPlayer = context.player();
            if (!(contextPlayer instanceof ServerPlayer player) || !(player.containerMenu instanceof KineticTransitMenu)) {
                return;
            }
            PlayerWaypointData.toggleFavorite(player, packet.waypointId);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
