package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.effect;

import org.joml.Matrix4fc;

/**
 * Hot air balloon screen-space distortion effect.
 * Veil AdvancedFbo/PostPipeline implementation disabled for MC 26.4.1 Milestone 1;
 * to be ported to Blaze3D RenderPipeline / AnvilLib rendering in Phase 3 polish.
 */
public class ClientBalloonEffectRenderer {

    public static void onRenderLevelStage(final Matrix4fc frustumMatrix,
                                          final Matrix4fc projectionMatrix,
                                          final int renderTick) {
        // Milestone 1 no-op until ported to MC 26.4.1 RenderPipeline
    }
}
