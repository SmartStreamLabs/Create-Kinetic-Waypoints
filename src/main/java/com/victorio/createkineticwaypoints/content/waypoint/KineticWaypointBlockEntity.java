package com.victorio.createkineticwaypoints.content.waypoint;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu;
import com.victorio.createkineticwaypoints.content.network.WaypointNetworkManager;
import com.victorio.createkineticwaypoints.content.network.WaypointVisibility;
import com.victorio.createkineticwaypoints.registry.ModBlockEntities;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class KineticWaypointBlockEntity extends KineticBlockEntity implements MenuProvider {
    private static final String ID_TAG = "WaypointId";
    private static final String NAME_TAG = "WaypointName";
    private static final String OWNER_TAG = "Owner";
    private static final String VISIBILITY_TAG = "Visibility";
    private static final String CHARGE_TAG = "TransitCharge";
    private static final String COOLDOWN_TAG = "CooldownTicks";
    private static final String CREATED_TAG = "CreatedGameTime";
    private static final String DISABLED_TAG = "Disabled";

    private UUID waypointId;
    private String waypointName = "";
    private UUID owner;
    private WaypointVisibility visibility = WaypointVisibility.PERSONAL;
    private double transitCharge;
    private int cooldownTicks;
    private long createdGameTime;
    private boolean disabled;
    private long lastRegistryRefresh;

    public KineticWaypointBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public KineticWaypointBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.KINETIC_WAYPOINT.get(), pos, state);
    }

    public void initialize(@Nullable Player placer) {
        if (level == null || level.isClientSide) {
            return;
        }
        if (waypointId == null) {
            waypointId = UUID.randomUUID();
        }
        if (owner == null && placer != null) {
            owner = placer.getUUID();
        }
        if (waypointName == null || waypointName.isBlank()) {
            waypointName = "Kinetic Waypoint " + worldPosition.getX() + ", " + worldPosition.getZ();
        }
        if (createdGameTime == 0) {
            createdGameTime = level.getGameTime();
        }
        visibility = ModServerConfig.defaultVisibility.get();
        WaypointNetworkManager.register(this);
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) {
            return;
        }
        if (waypointId == null) {
            initialize(null);
        }
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
        updateTransitCharge();
        if (level.getGameTime() - lastRegistryRefresh > 100) {
            WaypointNetworkManager.register(this);
            lastRegistryRefresh = level.getGameTime();
        }
    }

    private void updateTransitCharge() {
        transitCharge = Mth.clamp(transitCharge, 0.0, getMaximumTransitCharge());
        if (!canCharge()) {
            return;
        }
        double rpm = Math.min(Math.abs(getSpeed()), ModServerConfig.maximumChargeRPM.get());
        double generated = ModServerConfig.chargePerTickAt64RPM.get() * (rpm / 64.0);
        if (generated > 0) {
            transitCharge = Math.min(getMaximumTransitCharge(), transitCharge + generated);
            notifyUpdate();
        }
    }

    public boolean canCharge() {
        return !disabled && Math.abs(getSpeed()) >= ModServerConfig.minimumRPM.get() && !isOverStressed();
    }

    public boolean canTravelNow() {
        return !disabled && cooldownTicks <= 0 && Math.abs(getSpeed()) >= ModServerConfig.minimumRPM.get() && !isOverStressed();
    }

    public KineticWaypointStatus getStatus() {
        if (disabled) {
            return KineticWaypointStatus.DISABLED;
        }
        double speed = Math.abs(getSpeed());
        if (speed <= 0.0) {
            return KineticWaypointStatus.NO_POWER;
        }
        if (isOverStressed()) {
            return KineticWaypointStatus.OVERSTRESSED;
        }
        if (speed < ModServerConfig.minimumRPM.get()) {
            return KineticWaypointStatus.SPEED_TOO_LOW;
        }
        return transitCharge >= getMaximumTransitCharge() ? KineticWaypointStatus.READY : KineticWaypointStatus.CHARGING;
    }

    public boolean deductTransitCharge(int amount) {
        if (amount < 0 || transitCharge < amount) {
            return false;
        }
        transitCharge -= amount;
        notifyUpdate();
        return true;
    }

    public void setCooldown(int ticks) {
        cooldownTicks = Math.max(0, ticks);
        notifyUpdate();
    }

    public void setWaypointName(String name) {
        waypointName = sanitizeName(name);
        WaypointNetworkManager.register(this);
        notifyUpdate();
    }

    public void setVisibility(WaypointVisibility visibility) {
        this.visibility = visibility == null ? WaypointVisibility.PERSONAL : visibility;
        WaypointNetworkManager.register(this);
        notifyUpdate();
    }

    public static String sanitizeName(String raw) {
        String value = raw == null ? "" : raw.replaceAll("§.", "").trim();
        int max = ModServerConfig.maximumWaypointNameLength.get();
        if (value.length() > max) {
            value = value.substring(0, max);
        }
        return value.isBlank() ? "Kinetic Waypoint" : value;
    }

    public UUID getWaypointId() {
        return waypointId;
    }

    public String getWaypointName() {
        return waypointName == null || waypointName.isBlank() ? "Kinetic Waypoint" : waypointName;
    }

    public UUID getOwner() {
        return owner;
    }

    public WaypointVisibility getVisibility() {
        return visibility;
    }

    public double getTransitCharge() {
        return transitCharge;
    }

    public int getRoundedTransitCharge() {
        return Mth.floor(transitCharge);
    }

    public int getMaximumTransitCharge() {
        return ModServerConfig.maximumTransitCharge.get();
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public long getCreatedGameTime() {
        return createdGameTime;
    }

    public Direction getFacing() {
        return getBlockState().getValue(KineticWaypointBlock.HORIZONTAL_FACING);
    }

    @Override
    public void notifyUpdate() {
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.getChunkSource().blockChanged(worldPosition);
            serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (waypointId != null) {
            tag.putUUID(ID_TAG, waypointId);
        }
        tag.putString(NAME_TAG, getWaypointName());
        if (owner != null) {
            tag.putUUID(OWNER_TAG, owner);
        }
        tag.putString(VISIBILITY_TAG, visibility.getSerializedName());
        tag.putDouble(CHARGE_TAG, transitCharge);
        tag.putInt(COOLDOWN_TAG, cooldownTicks);
        tag.putLong(CREATED_TAG, createdGameTime);
        tag.putBoolean(DISABLED_TAG, disabled);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        waypointId = tag.hasUUID(ID_TAG) ? tag.getUUID(ID_TAG) : null;
        waypointName = tag.getString(NAME_TAG);
        owner = tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
        visibility = WaypointVisibility.byName(tag.getString(VISIBILITY_TAG));
        transitCharge = tag.getDouble(CHARGE_TAG);
        cooldownTicks = tag.getInt(COOLDOWN_TAG);
        createdGameTime = tag.getLong(CREATED_TAG);
        disabled = tag.getBoolean(DISABLED_TAG);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("Kinetic Speed: ")
                .append(Component.literal(Mth.floor(Math.abs(getSpeed())) + " RPM").withStyle(ChatFormatting.AQUA)));
        tooltip.add(Component.literal("Transit Charge: ")
                .append(Component.literal(getRoundedTransitCharge() + " / " + getMaximumTransitCharge() + " TC").withStyle(ChatFormatting.GOLD)));
        tooltip.add(Component.literal("Visibility: ")
                .append(Component.translatable("visibility.create_kinetic_waypoints." + visibility.getSerializedName()).withStyle(ChatFormatting.YELLOW)));
        tooltip.add(Component.literal("Waypoint Name: ")
                .append(Component.literal(getWaypointName()).withStyle(ChatFormatting.WHITE)));
        tooltip.add(Component.literal("Status: ").append(getStatus().translation().copy().withStyle(ChatFormatting.GREEN)));
        return true;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("screen.create_kinetic_waypoints.transit_network");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new KineticTransitMenu(containerId, inventory, worldPosition);
    }
}
