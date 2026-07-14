package com.victorio.createkineticwaypoints.content.menu;

import com.victorio.createkineticwaypoints.content.network.WaypointVisibility;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import com.victorio.createkineticwaypoints.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class WaypointConfigurationMenu extends AbstractContainerMenu {
    private final BlockPos sourcePos;
    private final String currentName;
    private final WaypointVisibility visibility;

    public WaypointConfigurationMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        super(ModMenus.WAYPOINT_CONFIGURATION.get(), containerId);
        sourcePos = buffer.readBlockPos();
        currentName = buffer.readUtf(80);
        visibility = buffer.readEnum(WaypointVisibility.class);
    }

    public WaypointConfigurationMenu(int containerId, Inventory inventory, BlockPos sourcePos) {
        super(ModMenus.WAYPOINT_CONFIGURATION.get(), containerId);
        this.sourcePos = sourcePos;
        this.currentName = "";
        this.visibility = WaypointVisibility.PERSONAL;
    }

    public static void writeClientData(FriendlyByteBuf buffer, KineticWaypointBlockEntity waypoint) {
        buffer.writeBlockPos(waypoint.getBlockPos());
        buffer.writeUtf(waypoint.getWaypointName());
        buffer.writeEnum(waypoint.getVisibility());
    }

    public BlockPos getSourcePos() {
        return sourcePos;
    }

    public String getCurrentName() {
        return currentName;
    }

    public WaypointVisibility getVisibility() {
        return visibility;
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
