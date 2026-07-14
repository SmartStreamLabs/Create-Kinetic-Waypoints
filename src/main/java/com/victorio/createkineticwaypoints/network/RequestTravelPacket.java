package com.victorio.createkineticwaypoints.network;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu;
import com.victorio.createkineticwaypoints.content.travel.TravelValidator;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RequestTravelPacket(UUID destinationId) implements CustomPacketPayload {
    public static final Type<RequestTravelPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "request_travel"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestTravelPacket> STREAM_CODEC =
            StreamCodec.ofMember(RequestTravelPacket::encode, RequestTravelPacket::decode);

    private void encode(RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(destinationId);
    }

    public static RequestTravelPacket decode(RegistryFriendlyByteBuf buffer) {
        return new RequestTravelPacket(buffer.readUUID());
    }

    public static void handle(RequestTravelPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!(player instanceof ServerPlayer serverPlayer) || !(serverPlayer.containerMenu instanceof KineticTransitMenu menu)) {
                return;
            }
            TravelValidator.tryTravel(serverPlayer, menu.getSourcePos(), packet.destinationId);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
