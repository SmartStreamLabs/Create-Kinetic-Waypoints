package com.victorio.createkineticwaypoints.registry;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlock;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointUpperBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateKineticWaypoints.MOD_ID);

    public static final DeferredBlock<KineticWaypointBlock> KINETIC_WAYPOINT = BLOCKS.register("kinetic_waypoint",
            () -> new KineticWaypointBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0f, 8.0f)
                    .sound(SoundType.WOOD)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));

    public static final DeferredBlock<KineticWaypointUpperBlock> KINETIC_WAYPOINT_UPPER = BLOCKS.register("kinetic_waypoint_upper",
            () -> new KineticWaypointUpperBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(4.0f, 8.0f)
                    .sound(SoundType.WOOD)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));

    private ModBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
