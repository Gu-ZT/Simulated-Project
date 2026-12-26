package dev.simulated_team.simulated.mixin.ponder;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.simulated_team.simulated.mixin_interface.ponder.PonderSceneExtension;
import net.createmod.ponder.foundation.ui.PonderSceneRenderState;
import net.createmod.ponder.foundation.ui.PonderSceneRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PonderSceneRenderer.class)
public class PonderUIMixin {
    @ModifyConstant(method = "renderToTexture(Lnet/createmod/ponder/foundation/ui/PonderSceneRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V", constant = @Constant(intValue = 0x66_000000, ordinal = 0))
    private int customShadowFade(final int constant, final PonderSceneRenderState state, final PoseStack ms, final SubmitNodeCollector collector) {
        final int alpha = (int) (((constant >>> 24) & 0xFF) * ((PonderSceneExtension) state.scene()).simulated$getBasePlateAnimationTimer(state.partialTicks()));
        return (alpha << 24) | (constant & 0x00_FFFFFF);
    }

    @Inject(method = "renderToTexture(Lnet/createmod/ponder/foundation/ui/PonderSceneRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 3, shift = At.Shift.AFTER))
    private void shadowTranslate(final PonderSceneRenderState state, final PoseStack ms, final SubmitNodeCollector collector, final CallbackInfo ci) {
        final Vec3 offset = ((PonderSceneExtension) state.scene()).simulated$getShadowOffset(state.partialTicks());
        ms.translate(offset.x, offset.y, offset.z);
    }
}
