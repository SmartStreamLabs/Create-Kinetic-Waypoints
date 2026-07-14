package com.victorio.createkineticwaypoints.content.network;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class WaypointNetworkSavedData extends SavedData {
    private static final String DATA_NAME = CreateKineticWaypoints.MOD_ID + "_network";

    private final Map<UUID, WaypointRecord> records = new LinkedHashMap<>();

    public static WaypointNetworkSavedData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        ServerLevel storageLevel = overworld == null ? level : overworld;
        return storageLevel.getDataStorage().computeIfAbsent(new SavedData.Factory<>(
                WaypointNetworkSavedData::new,
                WaypointNetworkSavedData::load), DATA_NAME);
    }

    public static WaypointNetworkSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        WaypointNetworkSavedData data = new WaypointNetworkSavedData();
        ListTag list = tag.getList("Waypoints", 10);
        for (int i = 0; i < list.size(); i++) {
            WaypointRecord.read(list.getCompound(i)).ifPresent(record -> data.records.put(record.id(), record));
        }
        return data;
    }

    public Collection<WaypointRecord> all() {
        return new ArrayList<>(records.values());
    }

    public Optional<WaypointRecord> get(UUID id) {
        return Optional.ofNullable(records.get(id));
    }

    public void put(WaypointRecord record) {
        records.put(record.id(), record);
        setDirty();
    }

    public void remove(UUID id) {
        if (records.remove(id) != null) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (WaypointRecord record : records.values()) {
            list.add(record.write());
        }
        tag.put("Waypoints", list);
        return tag;
    }
}
