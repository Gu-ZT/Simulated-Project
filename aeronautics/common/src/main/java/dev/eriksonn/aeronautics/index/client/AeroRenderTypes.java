package dev.eriksonn.aeronautics.index.client;

import dev.eriksonn.aeronautics.Aeronautics;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * RenderTypes for Aeronautics.
 * Veil tessellation shader bridge removed for MC 26.4.1 Vulkan+OpenGL compatibility.
 */
public final class AeroRenderTypes {

    public static final Identifier LEVITITE_SHADER = Aeronautics.path("levitite/levitite");

    private AeroRenderTypes() {
    }

    public static RenderType levitite() {
        return RenderTypes.translucentMovingBlock();
    }

    public static RenderType levititeGhosts() {
        return RenderTypes.translucentMovingBlock();
    }
}
