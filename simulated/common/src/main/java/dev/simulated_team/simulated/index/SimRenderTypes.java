package dev.simulated_team.simulated.index;

import dev.simulated_team.simulated.Simulated;
import net.createmod.ponder.enums.PonderSpecialTextures;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * RenderTypes for Simulated.
 * Uses Vulkan+OpenGL-safe MC 26.4.1 RenderTypes instead of removed Veil pinwheel shaders.
 */
public final class SimRenderTypes {

    private static final Identifier LOCK_TEXTURE = Simulated.path("textures/gui/lock.png");
    private static final Identifier ROPE_TEXTURE = Simulated.path("textures/block/rope_particle.png");

    private SimRenderTypes() {
    }

    public static RenderType staffOverlay() {
        return RenderTypes.translucentMovingBlock();
    }

    public static RenderType laser() {
        return RenderTypes.entityTranslucentEmissive(PonderSpecialTextures.BLANK.getLocation());
    }

    public static RenderType lens() {
        return RenderTypes.cutoutMovingBlock();
    }

    public static RenderType lock() {
        // 锁标记位于物体质心，需穿过自身的方块显示。
        return RenderTypes.textSeeThrough(LOCK_TEXTURE);
    }

    public static RenderType rope() {
        return RenderTypes.entityCutout(ROPE_TEXTURE);
    }

    public static RenderType spring(final Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }
}
