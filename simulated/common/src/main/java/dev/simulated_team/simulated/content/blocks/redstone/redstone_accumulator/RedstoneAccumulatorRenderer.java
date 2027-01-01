package dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.util.SimColors;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class RedstoneAccumulatorRenderer extends SmartBlockEntityRenderer<RedstoneAccumulatorBlockEntity> {
    public static Identifier SHADER_NAME = Simulated.path("redstone_accumulator/diode");
    public static RenderType DIODE_RENDER_TYPE = RenderTypes.cutoutMovingBlock();

    public RedstoneAccumulatorRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final RedstoneAccumulatorBlockEntity be, final float partialTicks, final PoseStack ms, final SubmitNodeCollector buffer, final int light, final int overlay) {
        final float litFrac = this.getLitFraction(be, partialTicks);
        final int tint = SimColors.redstone(litFrac);
        final int r = (tint >> 16) & 0xFF;
        final int g = (tint >> 8) & 0xFF;
        final int b = tint & 0xFF;

        final SuperByteBuffer render = CachedBuffers.partial(SimPartialModels.REDSTONE_ACCUMULATOR_DIODE, be.getBlockState())
                .color(r, g, b, 255);

        final Direction facing = be.getBlockState().getValue(RedstoneAccumulatorBlock.FACING);
        render.light(litFrac > 0.05f ? LightCoordsUtil.FULL_BRIGHT : light);
        render.translate(0.5, 0, 0.5);
        render.rotateYDegrees(AngleHelper.horizontalAngle(facing)).pushPose();
        render.submitInto(ms, buffer, DIODE_RENDER_TYPE);
    }

    private float getLitFraction(final RedstoneAccumulatorBlockEntity be, final float partialTicks) {
        final float state = Math.clamp(be.lerpedState.getValue(partialTicks) / 15.0f, 0.0f, 1.0f);
        // ^1.5 gamma curve matches the original shader ramp so low charge levels stay legible
        return (float) Math.pow(state, 1.5);
    }
}
