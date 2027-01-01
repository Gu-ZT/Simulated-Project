package dev.simulated_team.simulated.content.items.plunger_launcher;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetRenderHandler;
import com.simibubi.create.foundation.particle.AirParticleData;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.client.AnimatedItemModel;
import dev.simulated_team.simulated.content.entities.launched_plunger.LaunchedPlungerEntity;
import dev.simulated_team.simulated.index.SimItems;
import dev.simulated_team.simulated.mixin_interface.PlayerLaunchedPlungerExtension;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class PlungerLauncherItemRenderer extends AnimatedItemModel<PlungerLauncherItemRenderer.State> {
    private static final Identifier ITEM = Simulated.path("plunger_launcher");
    private static final Identifier BASE = ITEM.withPrefix("item/");
    private static final Identifier BODY = BASE.withSuffix("/plunger_tether");
    private static final Identifier JOINT = BASE.withSuffix("/spool_joint");
    private static final Identifier SPOOL = BASE.withSuffix("/tether_spool");
    public static final Definition<PlungerLauncherItemRenderer> MODEL = new Definition<>(ITEM, PlungerLauncherItemRenderer::new, BODY, JOINT, SPOOL);

    private static final HandFocus FOCUS = new HandFocus();
    private static boolean firedLeftHand;
    public final ItemQuads body, joint, spool;

    private PlungerLauncherItemRenderer(final ModelBaker baker) {
        super(baker, BASE);
        this.body = bakePart(baker, BODY);
        this.joint = bakePart(baker, JOINT);
        this.spool = bakePart(baker, SPOOL);
    }

    public static Vec3 getFirstPersonFocusPos() {
        return Minecraft.getInstance().gameRenderer.mainCamera().position().add(FOCUS.offset(firedLeftHand));
    }

    record State(ItemDisplayContext context, float cooldown, boolean tethered, boolean reloading) {
    }

    @Override
    protected State extractState(final ItemStack stack, final ItemDisplayContext context, final @Nullable Player holder) {
        if (holder == null) {
            return new State(context, 0, false, false);
        }
        final float pt = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        final float cooldown = holder.getCooldowns().getCooldownPercent(stack, pt);
        final @Nullable LaunchedPlungerEntity plunger = ((PlayerLaunchedPlungerExtension) holder).simulated$getLaunchedPlunger();
        final boolean tethered = plunger != null && !plunger.isRemoved() && plunger.getOther() == null;
        return new State(context, cooldown, tethered, PlungerLauncherItem.reloadCooldown);
    }

    @Override
    protected void render(final State state, final Draw draw) {
        final PoseStack pose = draw.pose();
        pose.scale(0.8f, 0.8f, 0.8f);
        pose.translate(0, 0, 0.15f);
        draw.centered(this.base, state.context, false);
        if (!state.tethered && state.cooldown <= 0.4f) {
            this.renderPlunger(draw, state, true);
        }
        if (state.tethered || state.cooldown <= 0.6f) {
            this.renderPlunger(draw, state, false);
        }
        if (state.context.firstPerson()) {
            pose.translate(2 / 16f, -1 / 16f, -4 / 16f);
            FOCUS.capture(pose, state.context);
        }
    }

    private void renderPlunger(final Draw draw, final State state, final boolean first) {
        final PoseStack pose = draw.pose();
        pose.pushPose();
        pose.translate((first ? -2 : 2) / 16f, -1 / 16f, -5 / 16f);
        if (state.reloading && state.cooldown > 0) {
            final float start = first ? 0.1f : 0.3f;
            final float slide = Math.clamp(Mth.map(state.cooldown, start, start + 0.3f, 0, 1), 0, 1);
            pose.translate(0, 0, -slide * slide * slide / 12);
        }
        // 皮搋子部件以接头为原点，和发射后的实体共用局部坐标。
        draw.part(this.body, state.context, draw.light());
        draw.part(this.joint, state.context, draw.light());
        pose.translate(0, 0, 3 / 16f);
        draw.part(this.spool, state.context, draw.light());
        pose.popPose();
    }

    public static class RenderHandler extends ShootableGadgetRenderHandler {

        public void basicShoot(final InteractionHand hand) {
            final LocalPlayer player = Minecraft.getInstance().player;

            if (player != null) {
                final boolean rightHand = hand == InteractionHand.MAIN_HAND ^ player.getMainArm() == HumanoidArm.LEFT;
                firedLeftHand = !rightHand;
                if (rightHand) {
                    this.rightHandAnimation = .2f;
                    this.dontReequipRight = false;
                } else {
                    this.leftHandAnimation = .2f;
                    this.dontReequipLeft = false;
                }

                final Vec3 muzzle = getFirstPersonFocusPos();
                for (int i = 0; i < Math.random() * 4; i++) {
                    final Vec3 m2 = VecHelper.offsetRandomly(player.getViewVector(0), player.level().getRandom(), 0.5f);
                    player.level().addParticle(new AirParticleData(1, 1 / 4f), muzzle.x, muzzle.y, muzzle.z, m2.x, m2.y, m2.z);
                }

                this.playSound(hand, player.position());
            }
        }

        @Override
        public void playSound(final InteractionHand hand, final Vec3 position) {

        }

        @Override
        protected boolean appliesTo(final ItemStack stack) {
            return SimItems.PLUNGER_LAUNCHER.is(stack.getItem());
        }

        @Override
        protected void transformTool(final PoseStack ms, final float flip, final float equipProgress, final float recoil, final float pt) {
            ms.translate(flip * -.1f, 0.05f, .14f);
            TransformStack.of(ms).rotateXDegrees(recoil * 80);
        }

        @Override
        protected void transformHand(final PoseStack ms, final float flip, final float equipProgress, final float recoil, final float pt) {
            ms.scale(0, 0, 0);
        }
    }
}
