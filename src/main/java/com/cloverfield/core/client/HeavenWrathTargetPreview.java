package com.cloverfield.core.client;

import com.cloverfield.core.CloverfieldCore;
import com.cloverfield.core.config.HeavenWrathConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.CustomBlockOutlineRenderer;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;

/** Visual-only target marker while the Heaven's Wrath key is held. */
@EventBusSubscriber(modid = CloverfieldCore.MOD_ID, value = Dist.CLIENT)
public final class HeavenWrathTargetPreview {
    private static final Identifier MARKER_TEXTURE =
            Identifier.fromNamespaceAndPath(CloverfieldCore.MOD_ID, "textures/effects/heavens_wrath_marker.png");
    private static final double SURFACE_OFFSET = 0.018D;
    private static final double MARKER_HALF_SIZE = 0.62D;
    private static final int FULL_BRIGHT = 0x00F000F0;
    private static final int NO_OVERLAY = 0;

    private HeavenWrathTargetPreview() {
    }

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player == null || event.getLevel() == null || !HeavenWrathKeybind.isLocallyHolding()) {
            return;
        }

        BlockHitResult hit = event.getHitResult();
        if (hit.getType() != HitResult.Type.BLOCK
                || player.distanceToSqr(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z)
                > HeavenWrathConfig.targetRange() * HeavenWrathConfig.targetRange()) {
            return;
        }

        BlockPos targetBlock = hit.getBlockPos().immutable();
        VoxelShape shape = event.getBlockState().getShape(
                event.getLevel(), targetBlock, CollisionContext.empty());
        if (shape.isEmpty()) {
            return;
        }

        double surfaceY = targetBlock.getY() + shape.max(Direction.Axis.Y) + SURFACE_OFFSET;
        double localX = hit.getLocation().x - targetBlock.getX();
        double localZ = hit.getLocation().z - targetBlock.getZ();
        event.addCustomRenderer(new MarkerRenderer(targetBlock, localX, localZ, surfaceY));
    }

    private record MarkerRenderer(BlockPos blockPos, double localX, double localZ, double surfaceY)
            implements CustomBlockOutlineRenderer {
        @Override
        public boolean render(
                BlockOutlineRenderState renderState,
                MultiBufferSource.BufferSource buffer,
                PoseStack poseStack,
                boolean translucentPass,
                net.minecraft.client.renderer.state.level.LevelRenderState levelRenderState) {

            poseStack.pushPose();
            poseStack.translate(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            VertexConsumer vertices = buffer.getBuffer(RenderTypes.entityTranslucentEmissive(MARKER_TEXTURE));
            long gameTime = Minecraft.getInstance().level == null ? 0L : Minecraft.getInstance().level.getGameTime();
            int pulseAlpha = 190 + (int) (Math.sin(gameTime * 0.22D) * 55.0D);
            PoseStack.Pose pose = poseStack.last();

            float left = (float) (localX - MARKER_HALF_SIZE);
            float right = (float) (localX + MARKER_HALF_SIZE);
            float front = (float) (localZ - MARKER_HALF_SIZE);
            float back = (float) (localZ + MARKER_HALF_SIZE);
            float y = (float) (surfaceY - blockPos.getY());

            vertex(vertices, pose, left, y, front, 0.0F, 0.0F, pulseAlpha);
            vertex(vertices, pose, left, y, back, 0.0F, 1.0F, pulseAlpha);
            vertex(vertices, pose, right, y, back, 1.0F, 1.0F, pulseAlpha);
            vertex(vertices, pose, right, y, front, 1.0F, 0.0F, pulseAlpha);

            poseStack.popPose();
            return true;
        }

        private static void vertex(
                VertexConsumer consumer, PoseStack.Pose pose,
                float x, float y, float z, float u, float v, int alpha) {
            consumer.addVertex(pose, x, y, z)
                    .setColor(255, 255, 255, alpha)
                    .setUv(u, v)
                    .setOverlay(NO_OVERLAY)
                    .setLight(FULL_BRIGHT)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }
}
