package com.victorio.createkineticwaypoints.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlock;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointUpperBlock;
import com.victorio.createkineticwaypoints.registry.ModBlocks;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;

public class KineticWaypointItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static final Direction ITEM_FACING = Direction.NORTH;
    private static final float CENTER_OFFSET = -0.5f;
    private static final float COGWHEEL_SIDE_OFFSET = 0.0f;
    private static final float COGWHEEL_Y_OFFSET = 9.5f;
    private static final float COGWHEEL_DEPTH = 3.6f;
    private static final float COGWHEEL_SCALE = 0.55f;
    private static final float STATIC_COGWHEEL_ANGLE = 25.0f;

    public KineticWaypointItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
        super(dispatcher, modelSet);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.0, CENTER_OFFSET, 0.0);

        BlockState lower = ModBlocks.KINETIC_WAYPOINT.get()
                .defaultBlockState()
                .setValue(KineticWaypointBlock.HORIZONTAL_FACING, ITEM_FACING);
        BlockState upper = ModBlocks.KINETIC_WAYPOINT_UPPER.get()
                .defaultBlockState()
                .setValue(KineticWaypointUpperBlock.FACING, ITEM_FACING);

        Minecraft.getInstance().getBlockRenderer()
                .renderSingleBlock(lower, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.pushPose();
        poseStack.translate(0.0, 1.0, 0.0);
        Minecraft.getInstance().getBlockRenderer()
                .renderSingleBlock(upper, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();

        renderStaticCogwheel(lower, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    private static void renderStaticCogwheel(BlockState state, PoseStack poseStack,
                                             MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        translateIntoChamber(poseStack, ITEM_FACING, COGWHEEL_SIDE_OFFSET, COGWHEEL_Y_OFFSET, COGWHEEL_DEPTH);
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(new Quaternionf(new AxisAngle4f((float) Math.toRadians(STATIC_COGWHEEL_ANGLE), 0.0f, 0.0f, 1.0f)));
        poseStack.scale(COGWHEEL_SCALE, COGWHEEL_SCALE, COGWHEEL_SCALE);
        poseStack.translate(-0.5, -0.5, -0.5);

        SuperByteBuffer cogwheel = CachedBuffers.partialFacingVertical(
                ModPartialModels.KINETIC_CORE_COGWHEEL, state, KineticWaypointBlock.getShaftConnectionFace(state));
        cogwheel.light(packedLight)
                .renderInto(poseStack, bufferSource.getBuffer(RenderType.cutoutMipped()));
        poseStack.popPose();
    }

    private static void translateIntoChamber(PoseStack poseStack, Direction frontFace, float sideOffsetPixels,
                                             float yOffsetPixels, float depthPixels) {
        Direction side = frontFace.getClockWise();
        double x = (frontFace.getStepX() * depthPixels + side.getStepX() * sideOffsetPixels) / 16.0;
        double z = (frontFace.getStepZ() * depthPixels + side.getStepZ() * sideOffsetPixels) / 16.0;
        poseStack.translate(x, yOffsetPixels / 16.0, z);
    }
}
