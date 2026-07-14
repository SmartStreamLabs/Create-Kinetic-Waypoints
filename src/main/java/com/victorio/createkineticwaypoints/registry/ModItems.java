package com.victorio.createkineticwaypoints.registry;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateKineticWaypoints.MOD_ID);

    public static final DeferredItem<Item> KINETIC_WAYPOINT = ITEMS.register("kinetic_waypoint",
            () -> new KineticWaypointBlockItem(ModBlocks.KINETIC_WAYPOINT.get(), new Item.Properties()));

    private ModItems() {
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
