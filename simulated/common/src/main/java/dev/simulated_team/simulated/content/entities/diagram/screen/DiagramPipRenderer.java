package dev.simulated_team.simulated.content.entities.diagram.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Vulkan/OpenGL-safe 3D Picture-in-Picture renderer for Contraption Diagrams.
 * Subtracts the 64-bit {@code focusCenter} from each {@link BlockPos} before casting to {@code float},
 * avoiding IEEE-754 float32 quantization artifacts on Sable SubLevel plots at coordinates &gt; 2^24.
 */
public final class DiagramPipRenderer extends PictureInPictureRenderer<DiagramPipRenderState> {

    @Override
    public Class<DiagramPipRenderState> getRenderStateClass() {
        return DiagramPipRenderState.class;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override
    protected void renderToTexture(final DiagramPipRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector) {
        final Minecraft minecraft = Minecraft.getInstance();
        final int guiScale = minecraft.gameRenderer.gameRenderState().windowRenderState.guiScale;
        final int width = (state.x1() - state.x0()) * guiScale;
        final int height = (state.y1() - state.y0()) * guiScale;
        final float scale = guiScale * state.scale();
        final BlockAndTintGetter level = state.level();

        minecraft.gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);

        final ModelBlockRenderer blockRenderer = new ModelBlockRenderer(false, true, minecraft.getBlockColors());

        poseStack.pushPose();
        poseStack.setIdentity();
        poseStack.translate(width / 2.0f, height / 2.0f, 0.0f);
        poseStack.scale(scale, -scale, scale);
        poseStack.rotate(state.rotation());

        final double cx = state.focusCenterX();
        final double cy = state.focusCenterY();
        final double cz = state.focusCenterZ();

        for (final BlockPos blockPos : BlockPos.betweenClosed(state.minPos(), state.maxPos())) {
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.isAir()) {
                continue;
            }
            final float relX = (float) (blockPos.getX() - cx);
            final float relY = (float) (blockPos.getY() - cy);
            final float relZ = (float) (blockPos.getZ() - cz);

            blockRenderer.tesselateBlock(
                    (ox, oy, oz, quad, instance) -> {
                        poseStack.pushPose();
                        poseStack.translate(relX + ox, relY + oy, relZ + oz);
                        submitQuad(collector, poseStack, quad, instance);
                        poseStack.popPose();
                    },
                    0.0f,
                    0.0f,
                    0.0f,
                    level,
                    blockPos,
                    blockState,
                    minecraft.getModelManager().getBlockStateModelSet().get(blockState),
                    blockState.getSeed(blockPos)
            );
        }

        final GameRenderer gameRenderer = minecraft.gameRenderer;
        final float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (final BlockPos blockPos : BlockPos.betweenClosed(state.minPos(), state.maxPos())) {
            final BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity == null) {
                continue;
            }
            final BlockEntityRenderer renderer = minecraft.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
            if (renderer == null) {
                continue;
            }
            final float relX = (float) (blockPos.getX() - cx);
            final float relY = (float) (blockPos.getY() - cy);
            final float relZ = (float) (blockPos.getZ() - cz);
            poseStack.pushPose();
            poseStack.translate(relX, relY, relZ);
            final BlockEntityRenderState beState = renderer.createRenderState();
            renderer.extractRenderState(blockEntity, beState, partialTick, Vec3.ZERO, null);
            renderer.submit(beState, poseStack, collector, gameRenderer.gameRenderState().levelRenderState.cameraRenderState);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static void submitQuad(
            final SubmitNodeCollector collector,
            final PoseStack poseStack,
            final BakedQuad quad,
            final QuadInstance instance
    ) {
        final QuadInstance copy = new QuadInstance();
        copy.setColor(instance.getColor());
        copy.setOverlayCoords(instance.overlayCoords());
        for (int i = 0; i < 4; i++) {
            copy.setBrightness(i, instance.getBrightness(i));
            copy.setLightCoords(i, instance.getLightCoords(i));
        }
        collector.submitCustomGeometry(
                poseStack,
                quad.materialInfo().itemRenderType(),
                (transform, buffer) -> buffer.putBakedQuad(transform, quad, copy)
        );
    }

    @Override
    protected float getTranslateY(final int height, final int guiScale) {
        return height / 2.0f;
    }

    @Override
    protected String getTextureLabel() {
        return "simulated_diagram";
    }
}
