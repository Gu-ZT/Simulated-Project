package dev.eriksonn.aeronautics.content.blocks.hot_air.hot_air_burner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import dev.eriksonn.aeronautics.index.AeroPartialModels;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.simulated_team.simulated.util.SimColors;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.enums.PonderSpecialTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class HotAirBurnerRenderer extends SmartBlockEntityRenderer<HotAirBurnerBlockEntity> {

    private static final int PUFF_COUNT = 6;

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

        final float intensity = be.getFlameIntensity(partialTicks);
        if (signalStrength > 0.0f && intensity > 0.01f) {
            renderFlame(be, partialTicks, intensity, ms, collector);
        }

        super.renderSafe(be, partialTicks, ms, collector, light, overlay);
    }

    private static void renderFlame(final HotAirBurnerBlockEntity be, final float partialTicks, final float intensity,
                                    final PoseStack ms, final SubmitNodeCollector collector) {
        final BlockPos pos = be.getBlockPos();
        final Vec3 center = Vec3.atCenterOf(pos);
        final Minecraft minecraft = Minecraft.getInstance();
        Vec3 camera = minecraft.gameRenderer.mainCamera().position();

        if (be.getLevel() instanceof PonderLevel && minecraft.getCameraEntity() != null) {
            camera = minecraft.getCameraEntity().getPosition(partialTicks);
        }

        final SubLevel sublevel = Sable.HELPER.getContaining(be);
        if (sublevel != null) {
            camera = sublevel.logicalPose().transformPositionInverse(camera);
        }

        final float angle = (float) Math.atan2(camera.z - center.z, camera.x - center.x);
        final boolean soulFire = be.getBlockState().getValue(HotAirBurnerBlock.VARIANT) == HotAirBurnerBlock.Variant.SOUL_FIRE;
        final float flameTime = (float) Mth.lerp(partialTicks, be.lastRenderTime, be.renderTime) + be.getTimeOffset();
        final RenderType flameType = RenderTypes.entityTranslucentEmissive(PonderSpecialTextures.BLANK.getLocation());

        ms.pushPose();
        ms.translate(0.5, 0.45, 0.5);
        ms.rotate(Axis.YP.rotation((float) (-angle + Math.PI * 0.5)));

        collector.submitCustomGeometry(ms, flameType, (pose, consumer) -> {
            final Matrix4f mat = pose.pose();
            final float maxHeight = 0.7f + intensity * 1.15f;
            final float speed = flameTime * 0.55f;

            for (int i = 0; i < PUFF_COUNT; i++) {
                final float phase = (i / (float) PUFF_COUNT + speed) % 1.0f;
                final float sway = ((i & 1) == 0 ? 1.0f : -1.0f) * 0.08f * (float) Math.sin(flameTime * 2.1f + i * 1.3f);
                final float yCenter = phase * maxHeight;
                final float radius = Mth.lerp(phase, 0.24f, 0.08f) * (0.65f + intensity * 0.55f);
                final float height = radius * 1.45f;
                final float alpha = (1.0f - phase * 0.85f) * Math.clamp(0.45f + intensity * 0.55f, 0.0f, 0.95f);

                final float r;
                final float g;
                final float b;
                if (soulFire) {
                    r = Mth.lerp(phase, 0.65f, 0.12f);
                    g = Mth.lerp(phase, 0.97f, 0.62f);
                    b = Mth.lerp(phase, 1.00f, 0.95f);
                } else {
                    r = Mth.lerp(phase, 1.00f, 0.92f);
                    g = Mth.lerp(phase, 0.92f, 0.28f);
                    b = Mth.lerp(phase, 0.42f, 0.04f);
                }

                final float zOffset = (i - PUFF_COUNT * 0.5f) * 0.004f;
                final float x0 = sway - radius;
                final float x1 = sway + radius;
                final float y0 = yCenter;
                final float y1 = yCenter + height;

                // Front & back quad for billboarded flame puff
                consumer.addVertex(mat, x0, y0, zOffset).setColor(r, g, b, alpha).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, 1);
                consumer.addVertex(mat, x1, y0, zOffset).setColor(r, g, b, alpha).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, 1);
                consumer.addVertex(mat, x1, y1, zOffset).setColor(r, g, b, alpha * 0.35f).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, 1);
                consumer.addVertex(mat, x0, y1, zOffset).setColor(r, g, b, alpha * 0.35f).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, 1);

                consumer.addVertex(mat, x0, y1, zOffset).setColor(r, g, b, alpha * 0.35f).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, -1);
                consumer.addVertex(mat, x1, y1, zOffset).setColor(r, g, b, alpha * 0.35f).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, -1);
                consumer.addVertex(mat, x1, y0, zOffset).setColor(r, g, b, alpha).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, -1);
                consumer.addVertex(mat, x0, y0, zOffset).setColor(r, g, b, alpha).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0, 0, -1);
            }
        });

        ms.popPose();
    }
}
