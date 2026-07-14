package com.victorio.createkineticwaypoints.content.menu;

import com.victorio.createkineticwaypoints.content.network.DestinationView;
import com.victorio.createkineticwaypoints.content.network.WaypointNetworkManager;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlock;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import com.victorio.createkineticwaypoints.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KineticTransitMenu extends AbstractContainerMenu {
    private final BlockPos sourcePos;
    private final List<DestinationView> destinations;
    private final String sourceName;

    public KineticTransitMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        super(ModMenus.KINETIC_TRANSIT.get(), containerId);
        sourcePos = buffer.readBlockPos();
        sourceName = buffer.readUtf(80);
        int count = buffer.readVarInt();
        destinations = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            destinations.add(DestinationView.read(buffer));
        }
    }

    public KineticTransitMenu(int containerId, Inventory inventory, BlockPos sourcePos) {
        super(ModMenus.KINETIC_TRANSIT.get(), containerId);
        this.sourcePos = sourcePos;
        this.sourceName = "";
        this.destinations = new ArrayList<>();
    }

    public static void writeClientData(FriendlyByteBuf buffer, ServerPlayer player, KineticWaypointBlockEntity source) {
        buffer.writeBlockPos(source.getBlockPos());
        buffer.writeUtf(source.getWaypointName());
        List<DestinationView> destinations = WaypointNetworkManager.buildDestinations(player, source);
        buffer.writeVarInt(destinations.size());
        for (DestinationView destination : destinations) {
            destination.write(buffer);
        }
    }

    public BlockPos getSourcePos() {
        return sourcePos;
    }

    public String getSourceName() {
        return sourceName;
    }

    public List<DestinationView> getDestinations() {
        return destinations;
    }

    public void setDestinationFavorite(UUID id, boolean favorite) {
        for (int i = 0; i < destinations.size(); i++) {
            DestinationView destination = destinations.get(i);
            if (destination.id().equals(id)) {
                destinations.set(i, new DestinationView(destination.id(), destination.name(), destination.dimension(),
                        destination.distance(), destination.visibility(), favorite, destination.cost(),
                        destination.current(), destination.unavailableReason()));
                return;
            }
        }
    }

    public Optional<KineticWaypointBlockEntity> getSource(Level level) {
        return KineticWaypointBlock.findMasterPos(level, sourcePos)
                .flatMap(pos -> WaypointNetworkManager.getWaypointBlockEntity(level, pos));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(sourcePos.getX() + 0.5, sourcePos.getY() + 0.5, sourcePos.getZ() + 0.5) < 64.0;
    }
}
