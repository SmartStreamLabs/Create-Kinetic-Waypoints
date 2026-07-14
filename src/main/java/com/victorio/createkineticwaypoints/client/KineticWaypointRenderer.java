package com.victorio.createkineticwaypoints.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlock;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointStatus;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class KineticWaypointRenderer implements BlockEntityRenderer<KineticWaypointBlockEntity> {
    private static final float MAIN_GEAR_Y_OFFSET = 9.5f;
    private static final float MAIN_GEAR_DEPTH = 3.6f;
    private static final float COGWHEEL_SCALE = 0.55f;
    private static final float STATUS_LAMP_SIDE_OFFSET = 4.5f;
    private static final float STATUS_LAMP_Y_OFFSET = 4.0f;
    private static final float STATUS_LAMP_DEPTH = 5.25f;

    public KineticWaypointRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(KineticWaypointBlockEntity waypoint, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = waypoint.getLevel();
        if (level == null) {
            return;
        }
        BlockState state = waypoint.getBlockState();
        Direction frontFace = state.getValue(KineticWaypointBlock.HORIZONTAL_FACING);
        Direction shaftFace = KineticWaypointBlock.getShaftConnectionFace(state);
        renderKineticCore(waypoint, state, frontFace, shaftFace, poseStack, bufferSource, packedLight);
        renderRealShaft(waypoint, state, shaftFace, poseStack, bufferSource, packedLight);
    }

    private static void renderKineticCore(KineticWaypointBlockEntity waypoint, BlockState state, Direction frontFace,
                                          Direction shaftFace, PoseStack poseStack, MultiBufferSource bufferSource,
                                          int packedLight) {
        Direction.Axis axis = shaftFace.getAxis();
        float baseAngle = mechanicalAngle(waypoint, axis);

        renderRotatingPartial(waypoint, state, frontFace, shaftFace, axis, ModPartialModels.KINETIC_CORE_COGWHEEL,
                poseStack, bufferSource, packedLight, 0.0f, MAIN_GEAR_Y_OFFSET, MAIN_GEAR_DEPTH, COGWHEEL_SCALE,
                baseAngle);
        renderStatusLamp(waypoint, state, frontFace, poseStack, bufferSource, packedLight);
    }

    private static void renderRealShaft(KineticWaypointBlockEntity waypoint, BlockState state, Direction shaftFace,
                                        PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        SuperByteBuffer shaft = CachedBuffers.partialFacing(ModPartialModels.KINETIC_WAYPOINT_SHAFT, state, shaftFace);
        KineticBlockEntityRenderer.renderRotatingBuffer(waypoint, shaft, poseStack,
                bufferSource.getBuffer(RenderType.cutoutMipped()), packedLight);
    }

    private static void renderRotatingPartial(KineticWaypointBlockEntity waypoint, BlockState state, Direction frontFace,
                                              Direction partialFacing, Direction.Axis axis, PartialModel partial, PoseStack poseStack,
                                              MultiBufferSource bufferSource, int packedLight, float sideOffsetPixels,
                                              float yOffsetPixels, float depthPixels, float scale, float angle) {
        poseStack.pushPose();
        translateIntoChamber(poseStack, frontFace, sideOffsetPixels, yOffsetPixels, depthPixels);
        if (scale != 1.0f) {
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5, -0.5, -0.5);
        }
        SuperByteBuffer buffer = CachedBuffers.partialFacingVertical(partial, state, partialFacing);
        KineticBlockEntityRenderer.kineticRotationTransform(buffer, waypoint, axis, angle, packedLight)
                .renderInto(poseStack, bufferSource.getBuffer(RenderType.cutoutMipped()));
        poseStack.popPose();
    }

    private static void renderStatusLamp(KineticWaypointBlockEntity waypoint, BlockState state, Direction frontFace,
                                         PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        translateIntoChamber(poseStack, frontFace, STATUS_LAMP_SIDE_OFFSET, STATUS_LAMP_Y_OFFSET, STATUS_LAMP_DEPTH);
        SuperByteBuffer lamp = CachedBuffers.partialFacing(ModPartialModels.KINETIC_CORE_STATUS_LAMP, state, frontFace);
        applyStatusColor(lamp, waypoint.getStatus());
        lamp.light(packedLight)
                .overlay(OverlayTexture.NO_OVERLAY)
                .renderInto(poseStack, bufferSource.getBuffer(RenderType.cutoutMipped()));
        poseStack.popPose();
    }

    private static float mechanicalAngle(KineticWaypointBlockEntity waypoint, Direction.Axis axis) {
        if (waypoint.isOverStressed() || Math.abs(waypoint.getSpeed()) <= 0.0f) {
            return 0.0f;
        }
        return KineticBlockEntityRenderer.getAngleForBe(waypoint, waypoint.getBlockPos(), axis);
    }

    private static void translateIntoChamber(PoseStack poseStack, Direction frontFace, float sideOffsetPixels,
                                             float yOffsetPixels, float depthPixels) {
        Direction side = frontFace.getClockWise();
        double x = (frontFace.getStepX() * depthPixels + side.getStepX() * sideOffsetPixels) / 16.0;
        double z = (frontFace.getStepZ() * depthPixels + side.getStepZ() * sideOffsetPixels) / 16.0;
        poseStack.translate(x, yOffsetPixels / 16.0, z);
    }

    private static void applyStatusColor(SuperByteBuffer lamp, KineticWaypointStatus status) {
        switch (status) {
            case NO_POWER -> lamp.color(95, 95, 90, 255);
            case SPEED_TOO_LOW -> lamp.color(178, 112, 36, 255);
            case CHARGING -> lamp.color(228, 124, 38, 255);
            case READY -> lamp.color(70, 190, 126, 255);
            case OVERSTRESSED -> lamp.color(210, 42, 35, 255);
            case DISABLED -> lamp.color(90, 18, 18, 255);
        };
    }
}
