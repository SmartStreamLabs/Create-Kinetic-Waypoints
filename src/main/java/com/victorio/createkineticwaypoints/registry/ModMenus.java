package com.victorio.createkineticwaypoints.registry;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu;
import com.victorio.createkineticwaypoints.content.menu.WaypointConfigurationMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateKineticWaypoints.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<KineticTransitMenu>> KINETIC_TRANSIT = MENUS.register("kinetic_transit",
            () -> IMenuTypeExtension.create(KineticTransitMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<WaypointConfigurationMenu>> WAYPOINT_CONFIGURATION = MENUS.register("waypoint_configuration",
            () -> IMenuTypeExtension.create(WaypointConfigurationMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
