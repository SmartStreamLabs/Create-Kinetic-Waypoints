package com.victorio.createkineticwaypoints.content.player;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class PlayerWaypointData {
    private static final String ROOT = CreateKineticWaypoints.MOD_ID;
    private static final String DISCOVERED = "Discovered";
    private static final String FAVORITES = "Favorites";

    private PlayerWaypointData() {
    }

    public static boolean discover(ServerPlayer player, UUID waypointId) {
        Set<UUID> discovered = read(player, DISCOVERED);
        boolean added = discovered.add(waypointId);
        if (added) {
            write(player, DISCOVERED, discovered);
        }
        return added;
    }

    public static boolean hasDiscovered(ServerPlayer player, UUID waypointId) {
        return read(player, DISCOVERED).contains(waypointId);
    }

    public static boolean isFavorite(ServerPlayer player, UUID waypointId) {
        return read(player, FAVORITES).contains(waypointId);
    }

    public static boolean toggleFavorite(ServerPlayer player, UUID waypointId) {
        Set<UUID> favorites = read(player, FAVORITES);
        boolean nowFavorite;
        if (favorites.contains(waypointId)) {
            favorites.remove(waypointId);
            nowFavorite = false;
        } else {
            favorites.add(waypointId);
            nowFavorite = true;
        }
        write(player, FAVORITES, favorites);
        return nowFavorite;
    }

    public static CompoundTag copyRoot(Player player) {
        return getRoot(player).copy();
    }

    public static void replaceRoot(Player player, CompoundTag root) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(ROOT, root.copy());
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private static Set<UUID> read(Player player, String key) {
        Set<UUID> values = new HashSet<>();
        ListTag list = getRoot(player).getList(key, 8);
        for (int i = 0; i < list.size(); i++) {
            try {
                values.add(UUID.fromString(list.getString(i)));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return values;
    }

    private static void write(Player player, String key, Set<UUID> values) {
        CompoundTag root = getRoot(player);
        ListTag list = new ListTag();
        for (UUID value : values) {
            list.add(StringTag.valueOf(value.toString()));
        }
        root.put(key, list);
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(ROOT, root);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private static CompoundTag getRoot(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(ROOT)) {
            persisted.put(ROOT, new CompoundTag());
            player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        }
        return persisted.getCompound(ROOT);
    }
}
