package dev.simulated_team.simulated.content.entities.diagram;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.simulated_team.simulated.index.SimPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.Blocks;

public class DiagramEntityRenderer extends EntityRenderer<DiagramEntity, DiagramEntityRenderer.DiagramRenderState> {

	public static class DiagramRenderState extends EntityRenderState {
		public int size = 1;
		public float yRot;
		public float xRot;
	}

	public DiagramEntityRenderer(final EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public DiagramRenderState createRenderState() {
		return new DiagramRenderState();
	}

	@Override
	public void extractRenderState(final DiagramEntity entity, final DiagramRenderState state, final float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.size = entity.size;
		state.yRot = entity.getYRot();
		state.xRot = entity.getXRot();
	}

	@Override
	public void submit(final DiagramRenderState state, final PoseStack ms, final SubmitNodeCollector collector, final CameraRenderState camera) {
		final PartialModel partialModel = state.size == 3 ? SimPartialModels.CONTRAPTION_DIAGRAM_3x3
			: state.size == 2 ? SimPartialModels.CONTRAPTION_DIAGRAM_2x2 : SimPartialModels.CONTRAPTION_DIAGRAM_1x1;
		final SuperByteBuffer sbb = CachedBuffers.partial(partialModel, Blocks.AIR.defaultBlockState());
		sbb.rotateYDegrees(-state.yRot)
			.rotateXDegrees(90.0F + state.xRot)
			.translate(-.5, -1 / 32f, -.5);
		if (state.size == 2) {
			sbb.translate(.5, 0, -.5);
		}

		sbb.disableDiffuse()
			.light(state.lightCoords)
			.submitInto(ms, collector, RenderTypes.solidMovingBlock());
		super.submit(state, ms, collector, camera);
	}

}
