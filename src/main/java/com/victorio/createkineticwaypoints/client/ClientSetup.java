package com.victorio.createkineticwaypoints.client;

import com.victorio.createkineticwaypoints.registry.ModItems;
import com.victorio.createkineticwaypoints.registry.ModBlockEntities;
import com.victorio.createkineticwaypoints.registry.ModMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.KINETIC_TRANSIT.get(), KineticTransitScreen::new);
        event.register(ModMenus.WAYPOINT_CONFIGURATION.get(), WaypointConfigurationScreen::new);
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.KINETIC_WAYPOINT.get(), KineticWaypointRenderer::new);
    }

    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(ModelResourceLocation.standalone(ModPartialModels.KINETIC_WAYPOINT_SHAFT.modelLocation()));
        event.register(ModelResourceLocation.standalone(ModPartialModels.KINETIC_CORE_COGWHEEL.modelLocation()));
        event.register(ModelResourceLocation.standalone(ModPartialModels.KINETIC_CORE_STATUS_LAMP.modelLocation()));
    }

    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private KineticWaypointItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    Minecraft minecraft = Minecraft.getInstance();
                    renderer = new KineticWaypointItemRenderer(
                            minecraft.getBlockEntityRenderDispatcher(),
                            minecraft.getEntityModels());
                }
                return renderer;
            }
        }, ModItems.KINETIC_WAYPOINT.get());
    }
}
