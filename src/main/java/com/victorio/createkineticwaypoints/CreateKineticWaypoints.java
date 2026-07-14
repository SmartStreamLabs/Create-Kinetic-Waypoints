package com.victorio.createkineticwaypoints;

import com.mojang.logging.LogUtils;
import com.simibubi.create.api.stress.BlockStressValues;
import com.victorio.createkineticwaypoints.client.ClientSetup;
import com.victorio.createkineticwaypoints.config.ModClientConfig;
import com.victorio.createkineticwaypoints.config.ModServerConfig;
import com.victorio.createkineticwaypoints.content.player.PlayerWaypointEvents;
import com.victorio.createkineticwaypoints.network.ModNetworking;
import com.victorio.createkineticwaypoints.registry.ModBlockEntities;
import com.victorio.createkineticwaypoints.registry.ModBlocks;
import com.victorio.createkineticwaypoints.registry.ModCreativeTabs;
import com.victorio.createkineticwaypoints.registry.ModItems;
import com.victorio.createkineticwaypoints.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(CreateKineticWaypoints.MOD_ID)
public class CreateKineticWaypoints {
    public static final String MOD_ID = "create_kinetic_waypoints";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateKineticWaypoints(IEventBus modBus, ModContainer modContainer) {
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModMenus.register(modBus);
        ModCreativeTabs.register(modBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, ModServerConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ModClientConfig.SPEC);
        modBus.addListener(this::commonSetup);
        modBus.addListener(ModNetworking::register);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener(ClientSetup::registerMenuScreens);
            modBus.addListener(ClientSetup::registerAdditionalModels);
            modBus.addListener(ClientSetup::registerRenderers);
            modBus.addListener(ClientSetup::registerClientExtensions);
        }

        NeoForge.EVENT_BUS.register(PlayerWaypointEvents.class);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BlockStressValues.IMPACTS.register(ModBlocks.KINETIC_WAYPOINT.get(),
                    () -> ModServerConfig.stressImpact.get());
        });
    }
}
