package dev.simulated_team.simulated.content.entities.diagram.screen;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.core.BlockPos;
import org.joml.Matrix3x2f;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * Picture-in-Picture render state for Contraption Diagram 3D SubLevel previews.
 * Stores {@code focusCenter} in 64-bit {@code double} so large Sable plot coordinates (&gt; 2^24)
 * are subtracted in double precision before converting per-block relative offsets to float32.
 */
public record DiagramPipRenderState(
        BlockAndTintGetter level,
        BlockPos minPos,
        BlockPos maxPos,
        double focusCenterX,
        double focusCenterY,
        double focusCenterZ,
        Quaternionf rotation,
        int x0,
        int y0,
        int x1,
        int y1,
        float scale,
        Matrix3x2f pose,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements PictureInPictureRenderState {

    public DiagramPipRenderState(
            final BlockAndTintGetter level,
            final BlockPos minPos,
            final BlockPos maxPos,
            final double focusCenterX,
            final double focusCenterY,
            final double focusCenterZ,
            final Quaternionf rotation,
            final int x0,
            final int y0,
            final int x1,
            final int y1,
            final float scale,
            final Matrix3x2f pose,
            final @Nullable ScreenRectangle scissorArea
    ) {
        this(
                level,
                minPos,
                maxPos,
                focusCenterX,
                focusCenterY,
                focusCenterZ,
                rotation,
                x0,
                y0,
                x1,
                y1,
                scale,
                pose,
                scissorArea,
                PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea)
        );
    }
}
