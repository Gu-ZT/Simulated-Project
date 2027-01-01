package dev.simulated_team.simulated.content.physics_staff;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.LevelPoseProviderExtension;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.SimulatedClient;
import dev.simulated_team.simulated.index.SimRenderTypes;
import net.createmod.catnip.outliner.LineOutline;
import net.createmod.catnip.render.PonderRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PhysicsStaffRenderHandler {
    private static final ContextKey<Effects> EFFECTS = new ContextKey<>(Simulated.path("physics_staff"));

    private record Selection(Vec3 position, Quaternionf orientation) {
    }

    private record Effects(List<List<Vector3d>> beams, List<Vec3> locks, @Nullable Selection selection) {
    }

    public static void extract(final ClientLevel level, final LevelRenderState state, final float pt) {
        final Minecraft client = Minecraft.getInstance();
        final @Nullable LocalPlayer player = client.player;
        if (player == null || client.gui.hud.isHidden()) {
            return;
        }
        final PhysicsStaffClientHandler handler = SimulatedClient.PHYSICS_STAFF_CLIENT_HANDLER;
        final List<List<Vector3d>> beams = handler.extractBeams(level, pt);
        if (!PhysicsStaffItem.isHolding(player)) {
            if (!beams.isEmpty()) {
                state.setRenderData(EFFECTS, new Effects(beams, List.of(), null));
            }
            return;
        }
        final List<Vec3> locks = new ArrayList<>();
        final @Nullable SubLevelContainer container = SubLevelContainer.getContainer(level);
        if (container != null) {
            for (final UUID id : handler.getLocks(level)) {
                if (container.getSubLevel(id) instanceof ClientSubLevel subLevel) {
                    locks.add(JOMLConversion.toMojang(subLevel.renderPose(pt).position()));
                }
            }
        }
        state.setRenderData(EFFECTS, new Effects(beams, locks, selection(level, player, pt)));
    }

    private static @Nullable Selection selection(final ClientLevel level, final LocalPlayer player, final float pt) {
        final PhysicsStaffClientHandler.@Nullable ClientDragSession session = SimulatedClient.PHYSICS_STAFF_CLIENT_HANDLER.getDragSession();
        final BlockPos pos;
        if (session != null) {
            final Vector3dc anchor = session.dragLocalAnchor();
            pos = BlockPos.containing(anchor.x(), anchor.y(), anchor.z());
        } else {
            final LevelPoseProviderExtension extension = (LevelPoseProviderExtension) level;
            extension.sable$pushPoseSupplier(subLevel -> ((ClientSubLevel) subLevel).renderPose(pt));
            final HitResult hit;
            try {
                hit = player.pick(PhysicsStaffItem.RANGE, pt, false);
            } finally {
                extension.sable$popPoseSupplier();
            }
            if (!(hit instanceof BlockHitResult block) || hit.getType() == HitResult.Type.MISS) {
                return null;
            }
            pos = block.getBlockPos();
        }
        final @Nullable ClientSubLevel subLevel = Sable.HELPER.getContainingClient(Vec3.atCenterOf(pos));
        if (subLevel == null) {
            return null;
        }
        final Pose3dc pose = subLevel.renderPose(pt);
        return new Selection(pose.transformPosition(Vec3.atLowerCornerOf(pos)), new Quaternionf(pose.orientation()));
    }

    public static void submit(final LevelRenderState state, final SubmitNodeCollector collector, final PoseStack pose) {
        final @Nullable Effects effects = state.getRenderData(EFFECTS);
        if (effects == null) {
            return;
        }
        final CameraRenderState camera = state.cameraRenderState;
        if (!effects.beams.isEmpty()) {
            collector.submitCustomGeometry(pose, PonderRenderTypes.outlineSolid(), (transform, buffer) -> {
                final PoseStack stack = new PoseStack();
                stack.last().set(transform);
                final LineOutline line = new LineOutline();
                final Vector4f color = new Vector4f(1);
                for (final List<Vector3d> path : effects.beams) {
                    for (int i = 1; i < path.size(); i++) {
                        line.bufferCuboidLine(stack, buffer, camera.pos, path.get(i - 1), path.get(i), 0.6f / 16, color, LightCoordsUtil.FULL_BRIGHT, true);
                    }
                }
            });
        }
        if (effects.selection != null) {
            pose.pushPose();
            pose.translate(effects.selection.position.subtract(camera.pos));
            pose.rotate(effects.selection.orientation);
            collector.submitShapeOutline(pose, Shapes.block(), RenderTypes.lines(), 0xFFBFBFBF, 2, false);
            pose.popPose();
        }
        for (final Vec3 lock : effects.locks) {
            pose.pushPose();
            pose.translate(lock.subtract(camera.pos));
            pose.rotate(camera.orientation);
            collector.submitCustomGeometry(pose, SimRenderTypes.lock(), (transform, buffer) -> {
                lockVertex(transform, buffer, 0, 1);
                lockVertex(transform, buffer, 1, 1);
                lockVertex(transform, buffer, 1, 0);
                lockVertex(transform, buffer, 0, 0);
            });
            pose.popPose();
        }
    }

    private static void lockVertex(final PoseStack.Pose pose, final VertexConsumer buffer, final float u, final float v) {
        buffer.addVertex(pose, u - 0.5f, 0.5f - v, 0).setColor(0xFFFFFFFF).setUv(u, v).setLight(LightCoordsUtil.FULL_BRIGHT);
    }
}
