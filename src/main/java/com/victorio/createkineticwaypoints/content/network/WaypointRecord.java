package com.victorio.createkineticwaypoints.content.network;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public record WaypointRecord(UUID id, BlockPos pos, ResourceKey<Level> dimension, String name, UUID owner,
                             WaypointVisibility visibility, Direction facing, long createdGameTime, boolean active) {
    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("Id", id);
        tag.putLong("Pos", pos.asLong());
        tag.putString("Dimension", dimension.location().toString());
        tag.putString("Name", name);
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        tag.putString("Visibility", visibility.getSerializedName());
        tag.putString("Facing", facing.getName());
        tag.putLong("CreatedGameTime", createdGameTime);
        tag.putBoolean("Active", active);
        return tag;
    }

    public static Optional<WaypointRecord> read(CompoundTag tag) {
        if (!tag.hasUUID("Id") || !tag.contains("Pos") || !tag.contains("Dimension")) {
            return Optional.empty();
        }
        UUID owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        Direction facing = Direction.byName(tag.getString("Facing"));
        if (facing == null || facing.getAxis().isVertical()) {
            facing = Direction.NORTH;
        }
        return Optional.of(new WaypointRecord(
                tag.getUUID("Id"),
                BlockPos.of(tag.getLong("Pos")),
                ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("Dimension"))),
                tag.getString("Name"),
                owner,
                WaypointVisibility.byName(tag.getString("Visibility")),
                facing,
                tag.getLong("CreatedGameTime"),
                !tag.contains("Active") || tag.getBoolean("Active")));
    }

    public WaypointRecord withName(String newName) {
        return new WaypointRecord(id, pos, dimension, newName, owner, visibility, facing, createdGameTime, active);
    }

    public WaypointRecord withVisibility(WaypointVisibility newVisibility) {
        return new WaypointRecord(id, pos, dimension, name, owner, newVisibility, facing, createdGameTime, active);
    }

    public WaypointRecord withFacing(Direction newFacing) {
        return new WaypointRecord(id, pos, dimension, name, owner, visibility, newFacing, createdGameTime, active);
    }

    public WaypointRecord inactive() {
        return new WaypointRecord(id, pos, dimension, name, owner, visibility, facing, createdGameTime, false);
    }
}
