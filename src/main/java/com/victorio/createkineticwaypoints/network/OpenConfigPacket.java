package com.victorio.createkineticwaypoints.network;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu;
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
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

public record OpenConfigPacket() implements CustomPacketPayload {
    public static final Type<OpenConfigPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "open_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenConfigPacket> STREAM_CODEC =
            StreamCodec.ofMember(OpenConfigPacket::encode, OpenConfigPacket::decode);

    private void encode(RegistryFriendlyByteBuf buffer) {
    }

    public static OpenConfigPacket decode(RegistryFriendlyByteBuf buffer) {
        return new OpenConfigPacket();
    }

    public static void handle(OpenConfigPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player contextPlayer = context.player();
            if (!(contextPlayer instanceof ServerPlayer player) || !(player.containerMenu instanceof KineticTransitMenu menu) || !(player.level() instanceof ServerLevel level)) {
                return;
            }
            Optional<KineticWaypointBlockEntity> waypoint = WaypointNetworkManager.getWaypointBlockEntity(level, menu.getSourcePos());
            if (waypoint.isEmpty() || !WaypointNetworkManager.canPlayerModify(player, waypoint.get())) {
                player.displayClientMessage(Component.translatable("message.create_kinetic_waypoints.travel_failed.permission_denied"), true);
                return;
            }
            KineticWaypointBlockEntity source = waypoint.get();
            player.openMenu(new MenuProvider() {
                @Override
                public Component getDisplayName() {
                    return Component.translatable("screen.create_kinetic_waypoints.configure");
                }

                @Nullable
                @Override
                public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                    return new WaypointConfigurationMenu(containerId, inventory, source.getBlockPos());
                }
            }, buffer -> WaypointConfigurationMenu.writeClientData(buffer, source));
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
