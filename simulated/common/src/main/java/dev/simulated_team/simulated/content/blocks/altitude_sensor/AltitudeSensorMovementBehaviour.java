package dev.simulated_team.simulated.content.blocks.altitude_sensor;

import net.minecraft.util.LightCoordsUtil;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Pair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;

public class AltitudeSensorMovementBehaviour implements MovementBehaviour {

    @Override
    public boolean disableBlockEntityRendering() {
        return true;
    }

    @Override
    public void tick(final MovementContext context) {
        MovementBehaviour.super.tick(context);

        // temporaryData <- (previousVisualHeight, visualHeight)
        final float yPos = (float) Sable.HELPER.projectOutOfSubLevel(context.world, JOMLConversion.toJOML(context.position)).y;
        if (context.temporaryData instanceof final Pair<?, ?> heights) {
            context.temporaryData = Pair.of(heights.getSecond(), yPos);
        } else {
            context.temporaryData = Pair.of(yPos, yPos);
        }
    }

    @Override
    public void renderInContraption(final MovementContext context, final VirtualRenderWorld renderWorld, final ContraptionMatrices matrices, final SubmitNodeCollector buffer) {
        final float lowSignal = context.blockEntityData.getFloatOr("low_signal", 0f);
        final float highSignal = context.blockEntityData.getFloatOr("high_signal", 0f);

        final float visualHeight;
        if (context.temporaryData instanceof final Pair<?, ?> heights) {
            visualHeight = ((float) heights.getFirst()) * (1 - AnimationTickHolder.getPartialTicks()) + (float) heights.getSecond() * AnimationTickHolder.getPartialTicks();
        } else {
            final Vector3d pos = context.position != null ? JOMLConversion.toJOML(context.position) : new Vector3d();
            visualHeight = (float) Sable.HELPER.projectOutOfSubLevel(context.world, pos).y;
        }

        final Level level = context.contraption.entity.level();
        final float y = (float) Mth.map(context.position.y, level.getMinY(), level.getMaxY(), 0.0f, 1.0f);
        final float value = Mth.clampedMap(y, 0.0f, 1.0f, lowSignal, highSignal);

        AltitudeSensorRenderer.render(context.state, 1000, value, visualHeight, matrices.getViewProjection(), matrices.getModel(), matrices.getWorld(), buffer, LightCoordsUtil.getLightCoords(renderWorld, context.localPos));
    }
}
