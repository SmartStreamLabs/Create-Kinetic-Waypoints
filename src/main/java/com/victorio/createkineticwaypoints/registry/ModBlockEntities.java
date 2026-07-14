package com.victorio.createkineticwaypoints.registry;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateKineticWaypoints.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticWaypointBlockEntity>> KINETIC_WAYPOINT = BLOCK_ENTITIES.register("kinetic_waypoint",
            () -> BlockEntityType.Builder.of(KineticWaypointBlockEntity::new, ModBlocks.KINETIC_WAYPOINT.get()).build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
