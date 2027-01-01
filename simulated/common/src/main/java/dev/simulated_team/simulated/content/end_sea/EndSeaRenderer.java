package dev.simulated_team.simulated.content.end_sea;

import com.mojang.blaze3d.vertex.PoseStack;
import net.createmod.ponder.enums.PonderSpecialTextures;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Renders a Vulkan+OpenGL-safe translucent layered sea surface when the current dimension
 * defines {@link EndSeaPhysics} (e.g. The End with the end_sea datapack).
 */
public class EndSeaRenderer {

    private static final float SEA_HALF_EXTENT = 224.0f;
    private static final float[][] LAYER_PALETTE = new float[][]{
            {0.080955f, 0.314821f, 0.661491f, 0.42f},
            {0.047281f, 0.315338f, 0.321970f, 0.34f},
            {0.196766f, 0.142899f, 0.214696f, 0.28f},
            {0.070006f, 0.243332f, 0.235792f, 0.22f},
            {0.027636f, 0.101689f, 0.100326f, 0.30f}
    };

    public static void tick() {
    }

    public static void render(final Camera camera, final GameRenderer gameRenderer) {
    }

    public static void submit(final LevelRenderState renderState, final SubmitNodeCollector collector, final PoseStack poseStack) {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        final EndSeaPhysics physics = EndSeaPhysicsData.of(level);
        if (physics == null) {
            return;
        }

        final Vec3 cameraPos = renderState.cameraRenderState.pos;
        final float baseY = (float) (physics.startY() - cameraPos.y);
        final float depthSign = physics.depthGradient() >= 0.0 ? -1.0f : 1.0f;
        final float time = (level.getGameTime() + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)) * 0.03f;
        final RenderType renderType = RenderTypes.entityTranslucentEmissive(PonderSpecialTextures.BLANK.getLocation());

        poseStack.pushPose();
        collector.submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
            final Matrix4f mat = pose.pose();
            for (int i = LAYER_PALETTE.length - 1; i >= 0; i--) {
                final float[] rgba = LAYER_PALETTE[i];
                final float wave = (float) Math.sin(time + i * 1.15f) * 0.18f;
                final float y = baseY + depthSign * (i * 2.5f) + wave;
                final float r = rgba[0];
                final float g = rgba[1];
                final float b = rgba[2];
                final float a = rgba[3];

                // Top face
                consumer.addVertex(mat, -SEA_HALF_EXTENT, y, -SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
                consumer.addVertex(mat, -SEA_HALF_EXTENT, y, SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
                consumer.addVertex(mat, SEA_HALF_EXTENT, y, SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);
                consumer.addVertex(mat, SEA_HALF_EXTENT, y, -SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 1, 0);

                // Bottom face so sea stays visible from below
                consumer.addVertex(mat, SEA_HALF_EXTENT, y, -SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, -1, 0);
                consumer.addVertex(mat, SEA_HALF_EXTENT, y, SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, -1, 0);
                consumer.addVertex(mat, -SEA_HALF_EXTENT, y, SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, -1, 0);
                consumer.addVertex(mat, -SEA_HALF_EXTENT, y, -SEA_HALF_EXTENT).setColor(r, g, b, a).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, -1, 0);
            }
        });
        poseStack.popPose();
    }
}
