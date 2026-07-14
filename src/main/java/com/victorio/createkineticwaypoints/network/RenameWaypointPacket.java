package com.victorio.createkineticwaypoints.network;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.menu.WaypointConfigurationMenu;
import com.victorio.createkineticwaypoints.content.network.WaypointNetworkManager;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RenameWaypointPacket(String name) implements CustomPacketPayload {
    public static final Type<RenameWaypointPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "rename_waypoint"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RenameWaypointPacket> STREAM_CODEC =
            StreamCodec.ofMember(RenameWaypointPacket::encode, RenameWaypointPacket::decode);

    private void encode(RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(name);
    }

    public static RenameWaypointPacket decode(RegistryFriendlyByteBuf buffer) {
        return new RenameWaypointPacket(buffer.readUtf(80));
    }

    public static void handle(RenameWaypointPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player contextPlayer = context.player();
            if (!(contextPlayer instanceof ServerPlayer player) || !(player.containerMenu instanceof WaypointConfigurationMenu menu) || !(player.level() instanceof ServerLevel level)) {
                return;
            }
            Optional<KineticWaypointBlockEntity> waypoint = WaypointNetworkManager.getWaypointBlockEntity(level, menu.getSourcePos());
            if (waypoint.isEmpty() || !WaypointNetworkManager.canPlayerModify(player, waypoint.get())) {
                return;
            }
            waypoint.get().setWaypointName(packet.name);
            player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.waypoint_renamed", waypoint.get().getWaypointName()), true);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
