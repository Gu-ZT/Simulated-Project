package dev.simulated_team.simulated.mixin.hold_interaction;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.equipment.goggles.GoggleOverlayRenderer;
import dev.simulated_team.simulated.index.SimClickInteractions;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GoggleOverlayRenderer.class)
public class GoggleOverlayRendererMixin {
    @Shadow public static int hoverTicks;

    @Inject(method = "renderOverlay", at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(FFF)F", shift = At.Shift.BEFORE), remap = false)
    private static void decrementRenderTicks(final CallbackInfo ci) {
        if (SimClickInteractions.STEERING_WHEEL_MANAGER.isActive()) {
            hoverTicks = Math.clamp(hoverTicks - 2, 0, 24);
        }
    }

    @WrapOperation(method = "renderOverlay", at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(FFF)F"), remap = false)
    private static float fixPartialTicks(final float value, final float min, final float max, final Operation<Float> original) {
        if (SimClickInteractions.STEERING_WHEEL_MANAGER.isActive()) {
            return Math.clamp(hoverTicks - AnimationTickHolder.getPartialTicksUI(), 0, 24) / 24;
        }
        return original.call(value, min, max);
    }

    @Inject(method = "renderOverlay", at = @At(value = "INVOKE", target = "Ljava/lang/Math;clamp(FFF)F"), remap = false, cancellable = true)
    private static void dontRenderTheText(final GuiGraphicsExtractor guiGraphics, final CallbackInfo ci) {
        if (hoverTicks - AnimationTickHolder.getPartialTicksUI() <= 0) {
            ci.cancel();
        }
    }
}