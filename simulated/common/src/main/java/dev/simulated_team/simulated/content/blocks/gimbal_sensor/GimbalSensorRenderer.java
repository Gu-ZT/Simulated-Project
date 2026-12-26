package dev.simulated_team.simulated.content.blocks.gimbal_sensor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.simulated_team.simulated.index.SimPartialModels;
import dev.simulated_team.simulated.util.SimColors;
import dev.simulated_team.simulated.util.SimDirectionUtil;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;

public class GimbalSensorRenderer extends SafeBlockEntityRenderer<GimbalSensorBlockEntity> {
    public GimbalSensorRenderer(final BlockEntityRendererProvider.Context context) {

    }

    @Override
    protected void renderSafe(final GimbalSensorBlockEntity be, final float partialTicks, final PoseStack ms, final SubmitNodeCollector buffer, final int light, final int overlay) {
        FilteringRenderer.renderOnBlockEntity(be, partialTicks, ms, buffer, light, overlay);

        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            return;
        }

        final Quaternionf Q = be.getBaseQuaternion();

        // Render Redstone Indicators
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        for (final Direction direction : SimDirectionUtil.Y_AXIS_PLANE) {
            ms.pushPose();
            final SuperByteBuffer indicator = CachedBuffers.partial(SimPartialModels.GIMBAL_SENSOR_INDICATOR, be.getBlockState());

            indicator.rotateToFace(direction);
            indicator.translate(0, 0, -0.5);
            final float signalStrength = Math.max(be.getPower(direction), 0) / 15.0F;
            final int color = SimColors.redstone(signalStrength);
            indicator.light(light)
                    .color(color)
                    .submitInto(ms, buffer, RenderTypes.cutoutMovingBlock());

            ms.popPose();
        }

        ms.popPose();
        be.applyPrimaryQuaternion(Q, partialTicks);
        this.apply(SimPartialModels.GIMBAL_SENSOR_GIMBAL, be, Q, light, ms, buffer);
        be.applySecondaryQuaternion(Q, partialTicks);
        this.apply(SimPartialModels.GIMBAL_SENSOR_COMPASS, be, Q, light, ms, buffer);
        be.applyCompassQuaternion(Q, partialTicks);
        this.apply(SimPartialModels.GIMBAL_SENSOR_NEEDLE, be, Q, light, ms, buffer);
    }

    private void apply(final PartialModel model, final GimbalSensorBlockEntity te, final Quaternionf Q, final int light, final PoseStack ms, final SubmitNodeCollector collector) {
        final SuperByteBuffer buf = CachedBuffers.partial(model, te.getBlockState());
        buf.rotateCentered(Q);
        buf.translate(0.5, 0.5, 0.5);
        buf.light(light).submitInto(ms, collector, RenderTypes.cutoutMovingBlock());
    }
}
