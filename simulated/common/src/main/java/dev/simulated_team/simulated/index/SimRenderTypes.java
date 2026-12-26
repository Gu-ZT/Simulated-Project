package dev.simulated_team.simulated.index;

import com.simibubi.create.foundation.render.RenderTypes;
import dev.simulated_team.simulated.Simulated;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.Identifier;

/**
 * RenderTypes for Simulated.
 * Veil pinwheel shaders were removed for MC 26.4.1 Vulkan+OpenGL compatibility;
 * standard RenderTypes are used as Milestone 1 fallbacks until custom RenderPipelines are added.
 */
public final class SimRenderTypes {

    private static final Identifier LOCK_TEXTURE = Simulated.path("textures/gui/lock.png");
    private static final Identifier ROPE_TEXTURE = Simulated.path("textures/block/rope_particle.png");

    private SimRenderTypes() {
    }

    public static RenderType staffOverlay() {
        return RenderType.translucent();
    }

    public static RenderType laser() {
        return RenderType.entityTranslucent(ROPE_TEXTURE);
    }

    public static RenderType lens() {
        return RenderType.cutoutMipped();
    }

    public static RenderType lock() {
        return RenderType.entityTranslucent(LOCK_TEXTURE);
    }

    public static RenderType rope() {
        return RenderType.entityCutoutNoCull(ROPE_TEXTURE);
    }

    public static RenderType itemGlowingSolid(boolean shadersActive) {
        return shadersActive ? Sheets.solidBlockSheet() : RenderTypes.itemGlowingSolid();
    }

    public static RenderType itemGlowingTranslucent(boolean shadersActive) {
        return shadersActive ? Sheets.translucentCullBlockSheet() : RenderTypes.itemGlowingTranslucent();
    }

    public static RenderType spring(final Identifier texture) {
        return RenderType.entityCutout(texture);
    }
}
