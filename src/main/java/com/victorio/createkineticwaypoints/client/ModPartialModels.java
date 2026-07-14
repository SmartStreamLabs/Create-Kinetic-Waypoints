package com.victorio.createkineticwaypoints.client;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;

public final class ModPartialModels {
    public static final PartialModel KINETIC_WAYPOINT_SHAFT = PartialModel.of(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "block/kinetic_waypoint_shaft"));
    public static final PartialModel KINETIC_CORE_COGWHEEL = PartialModel.of(
            ResourceLocation.fromNamespaceAndPath("create", "block/cogwheel_shaftless"));
    public static final PartialModel KINETIC_CORE_STATUS_LAMP = PartialModel.of(
            ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID, "block/kinetic_core_status_lamp"));

    private ModPartialModels() {
    }
}
