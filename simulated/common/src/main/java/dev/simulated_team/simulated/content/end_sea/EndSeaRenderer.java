package dev.simulated_team.simulated.content.end_sea;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;

/**
 * Renders the end-sea effect.
 * Veil ShaderProgram/AdvancedFbo implementation disabled for MC 26.4.1 Milestone 1;
 * to be ported to Blaze3D RenderPipeline / AnvilLib rendering in Phase 3 polish.
 */
public class EndSeaRenderer {

    public static void tick() {
    }

    public static void render(final Camera camera, final GameRenderer gameRenderer) {
        // Milestone 1 no-op until ported to MC 26.4.1 RenderPipeline
    }
}
