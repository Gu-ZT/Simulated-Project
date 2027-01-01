package dev.simulated_team.simulated.content.physics_staff;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.SimulatedClient;
import dev.simulated_team.simulated.client.AnimatedItemModel;
import dev.simulated_team.simulated.util.SimMathUtils;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

public final class PhysicsStaffItemRenderer extends AnimatedItemModel<PhysicsStaffItemRenderer.State> {
    private static final Identifier ITEM = Simulated.path("creative_physics_staff");
    private static final Identifier BASE = ITEM.withPrefix("item/");
    private static final Identifier CORE = BASE.withSuffix("/core");
    private static final Identifier GLOW = BASE.withSuffix("/core_glow");
    private static final Identifier RING = BASE.withSuffix("/ring");
    private static final Identifier SIGMA = BASE.withSuffix("/sigma");
    private static final Identifier INNER = BASE.withSuffix("/inner_cube");
    private static final Identifier OUTER = BASE.withSuffix("/outer_cube");
    public static final Definition<PhysicsStaffItemRenderer> MODEL = new Definition<>(ITEM, PhysicsStaffItemRenderer::new, CORE, GLOW, RING, SIGMA, INNER, OUTER);

    private static final HandFocus FOCUS = new HandFocus();
    private final ItemQuads core, glow, ring, sigma, inner, outer;

    private PhysicsStaffItemRenderer(final ModelBaker baker) {
        super(baker, BASE);
        this.core = bakePart(baker, CORE);
        this.glow = bakePart(baker, GLOW);
        this.ring = bakePart(baker, RING);
        this.sigma = bakePart(baker, SIGMA);
        this.inner = bakePart(baker, INNER);
        this.outer = bakePart(baker, OUTER);
    }

    static Vec3 getFirstPersonFocusPos(final boolean leftHand) {
        return FOCUS.offset(leftHand);
    }

    record State(ItemDisplayContext context, float extension, float cubeScale, @Nullable Quaternionf rotation, @Nullable Quaternionf cubeOrientation) {
    }

    @Override
    protected State extractState(final ItemStack stack, final ItemDisplayContext context, final @Nullable Player holder) {
        final PhysicsStaffClientHandler handler = SimulatedClient.PHYSICS_STAFF_CLIENT_HANDLER;
        final float pt = AnimationTickHolder.getPartialTicks();
        float extension = 0;
        float cubeScale = 0;
        if (holder != null && holder.isLocalPlayer()) {
            extension = Mth.lerp(pt, handler.previousExtension, handler.extension);
            cubeScale = Mth.lerp(pt, handler.previousCubeScale, handler.cubeScale);
        } else if (holder != null) {
            final PhysicsStaffClientHandler.@Nullable PhysicsBeam beam = handler.beams.get(holder.getUUID());
            if (beam != null) {
                extension = Mth.lerp(pt, beam.previousExtension, beam.extension);
                cubeScale = Mth.lerp(pt, beam.previousCubeScale, beam.cubeScale);
            }
        }

        @Nullable Quaternionf rotation = null;
        @Nullable Quaternionf cubeOrientation = null;
        if (context.firstPerson()) {
            rotation = new Quaternionf();
            final PhysicsStaffClientHandler.@Nullable ClientDragSession session = handler.getDragSession();
            if (holder != null && session != null && session.dragSubLevel() instanceof ClientSubLevel subLevel) {
                final Vector3d anchor = subLevel.renderPose().transformPosition(new Vector3d(session.dragLocalAnchor()));
                final Vector3d direction = anchor.sub(JOMLConversion.toJOML(holder.getEyePosition(pt))).normalize();
                Minecraft.getInstance().gameRenderer.mainCamera().rotation().transformInverse(direction);
                final Quaternionf aim = SimMathUtils.getQuaternionfFromVectorRotation(new Vector3d(0, 0, -1), direction);
                rotation.rotateY(-Mth.HALF_PI).mul(aim.slerp(new Quaternionf(), 0.6f)).rotateY(Mth.HALF_PI);
                handler.lastCubeOrientation.set(session.dragOrientation());
            }
            final float tilt = Mth.lerp(pt, handler.previousTilt, handler.tilt);
            rotation.rotateZ((float) Math.toRadians((tilt + 1) * (context.leftHand() ? 30.5f : -30.5f)));
            cubeOrientation = new Quaternionf(handler.lastCubeOrientation);
        }
        return new State(context, extension, Math.clamp(Mth.lerp(cubeScale, -0.05f, 1f), 0, 1) * 0.8f, rotation, cubeOrientation);
    }

    @Override
    protected void render(final State state, final Draw draw) {
        final PoseStack pose = draw.pose();
        if (state.rotation != null) {
            pose.rotate(state.rotation);
        }
        draw.centered(this.base, state.context, false);
        draw.centered(this.core, state.context, true);
        draw.centered(this.glow, state.context, true);

        pose.pushPose();
        pose.translate(0, 6.5f / 16, 0);
        draw.centered(this.ring, state.context, false);
        pose.popPose();

        pose.translate(0, 9 / 16f, 0);
        for (int i = 0; i < 2; i++) {
            pose.pushPose();
            pose.rotate(Axis.YP.rotationDegrees(i * 180));
            pose.translate(-3 / 16f, 0, 0);
            pose.rotate(Axis.ZP.rotationDegrees(state.extension * 20));
            draw.centered(this.sigma, state.context, false);
            pose.popPose();
        }
        pose.translate(0, 6 / 16f, 0);
        if (state.context.firstPerson()) {
            FOCUS.capture(pose, state.context);
        }
        if (state.cubeScale <= 0) {
            return;
        }
        if (state.cubeOrientation != null) {
            // 立方体跟随拖拽物体的朝向，不随杖身一起倾斜。
            final Matrix4f rotation = new Matrix4f(pose.last().pose()).m30(0).m31(0).m32(0);
            pose.mulPose(rotation.invert().rotate(state.cubeOrientation));
        }
        pose.scale(state.cubeScale, state.cubeScale, state.cubeScale);
        draw.centered(this.inner, state.context, true);
        pose.scale(1.2f, 1.2f, 1.2f);
        draw.centered(this.outer, state.context, true);
    }
}
