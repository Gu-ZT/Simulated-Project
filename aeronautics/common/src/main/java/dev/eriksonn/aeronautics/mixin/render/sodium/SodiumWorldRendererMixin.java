package dev.eriksonn.aeronautics.mixin.render.sodium;

import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Priority <1000 to apply before sable.
 * Veil tessellation shader uniforms removed for MC 26.4.1; re-enable once Levitite uses a 26.4.1 RenderPipeline.
 */
@Mixin(value = SodiumWorldRenderer.class, priority = 990)
public class SodiumWorldRendererMixin {
}
