package com.victorio.createkineticwaypoints.network;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.menu.WaypointConfigurationMenu;
import com.victorio.createkineticwaypoints.content.network.WaypointNetworkManager;
import com.victorio.createkineticwaypoints.content.network.WaypointVisibility;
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

public record ChangeVisibilityPacket(WaypointVisibility visibility) implements CustomPacketPayload {
    public static final Type<ChangeVisibilityPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "change_visibility"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeVisibilityPacket> STREAM_CODEC =
            StreamCodec.ofMember(ChangeVisibilityPacket::encode, ChangeVisibilityPacket::decode);

    private void encode(RegistryFriendlyByteBuf buffer) {
        buffer.writeEnum(visibility);
    }

    public static ChangeVisibilityPacket decode(RegistryFriendlyByteBuf buffer) {
        return new ChangeVisibilityPacket(buffer.readEnum(WaypointVisibility.class));
    }

    public static void handle(ChangeVisibilityPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player contextPlayer = context.player();
            if (!(contextPlayer instanceof ServerPlayer player) || !(player.containerMenu instanceof WaypointConfigurationMenu menu) || !(player.level() instanceof ServerLevel level)) {
                return;
            }
            Optional<KineticWaypointBlockEntity> waypoint = WaypointNetworkManager.getWaypointBlockEntity(level, menu.getSourcePos());
            if (waypoint.isEmpty() || !WaypointNetworkManager.canPlayerModify(player, waypoint.get())) {
                return;
            }
            if (packet.visibility == WaypointVisibility.GLOBAL && !player.hasPermissions(2) && !ModServerConfig.allowSurvivalGlobalWaypoints.get()) {
                player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.global_requires_operator"), true);
                return;
            }
            waypoint.get().setVisibility(packet.visibility);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
