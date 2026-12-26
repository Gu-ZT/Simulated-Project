package dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.eriksonn.aeronautics.index.AeroPartialModels;
import dev.simulated_team.simulated.util.SimColors;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class HotAirBurnerRenderer extends SmartBlockEntityRenderer<HotAirBurnerBlockEntity> {

    public HotAirBurnerRenderer(final BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(final HotAirBurnerBlockEntity be, final float partialTicks, final PoseStack ms, final SubmitNodeCollector collector, final int light, final int overlay) {
        final float signalStrength = Math.max(0, be.getSignalStrength() / 15F);
        final SuperByteBuffer indicator = CachedBuffers.partial(AeroPartialModels.HOT_AIR_BURNER_INDICATOR, be.getBlockState());
        indicator.light(light)
                .color(SimColors.redstone(signalStrength))
                .submitInto(ms, collector, RenderTypes.cutoutMovingBlock());

        // Milestone 1: Veil burner_flame ShaderProgram removed for MC 26.4.1; flame shader to be ported to RenderPipeline in Phase 3.
        super.renderSafe(be, partialTicks, ms, collector, light, overlay);
    }
}
