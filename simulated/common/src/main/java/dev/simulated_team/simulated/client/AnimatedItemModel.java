package dev.simulated_team.simulated.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.model.standalone.UnbakedStandaloneModel;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 动态物品只应用一次主体的显示变换。各部件使用物品图集，按持有者和视角提取本帧的动画状态。
 */
public abstract class AnimatedItemModel<S> implements ItemModel, SpecialModelRenderer<S> {
    private final ModelRenderProperties properties;
    private final Vector3fc[] extents;
    protected final ItemQuads base;

    protected AnimatedItemModel(final ModelBaker baker, final Identifier id) {
        final ResolvedModel model = baker.getModel(id);
        this.properties = ModelRenderProperties.fromResolvedModel(baker, model, model.getTopTextureSlots());
        this.base = bakePart(baker, id);
        this.extents = CuboidItemModelWrapper.computeExtents(this.base.all());
    }

    protected static ItemQuads bakePart(final ModelBaker baker, final Identifier id) {
        final ResolvedModel model = baker.getModel(id);
        return ItemQuads.split(model.bakeTopGeometry(model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY).getAll());
    }

    @Override
    public final void update(final ItemStackRenderState output, final ItemStack item, final ItemModelResolver resolver,
                             final ItemDisplayContext context, final @Nullable ClientLevel level, final @Nullable ItemOwner owner, final int seed) {
        final boolean held = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        final @Nullable Player holder = held && owner != null && owner.asLivingEntity() instanceof Player player ? player : null;
        final S state = this.extractState(item, context, holder);
        final ItemStackRenderState.LayerRenderState layer = output.newLayer();
        this.properties.applyToLayer(layer, context);
        layer.setExtents(() -> this.extents);
        layer.setupSpecialModel(this, state);
        output.appendModelIdentityElement(this);
        if (item.hasFoil()) {
            layer.setFoilType(FoilType.STANDARD);
            output.appendModelIdentityElement(FoilType.STANDARD);
            output.setAnimated();
        }
    }

    @Override
    public final S extractArgument(final ItemStack stack) {
        return this.extractState(stack, ItemDisplayContext.NONE, null);
    }

    protected abstract S extractState(ItemStack stack, ItemDisplayContext context, @Nullable Player holder);

    @Override
    public final void getExtents(final Consumer<Vector3fc> output) {
        Arrays.stream(this.extents).forEach(output);
    }

    @Override
    public final void submit(final @Nullable S state, final PoseStack pose, final SubmitNodeCollector collector,
                             final int light, final int overlay, final boolean foil, final int outline) {
        if (state != null) {
            // 原版已将模型中心移到原点。撤销这次平移，使部件能绕各自的中心旋转。
            pose.translate(0.5f, 0.5f, 0.5f);
            this.render(state, new Draw(pose, collector, light, overlay, outline, foil ? FoilType.STANDARD : FoilType.NONE));
        }
    }

    protected abstract void render(S state, Draw draw);

    private static final Matrix4f HAND_TO_VIEW = new Matrix4f();

    public static void captureHandTransform(final PoseStack pose, final FirstPersonHandsAndItemsRenderState hands) {
        final var renderer = Minecraft.getInstance().gameRenderer;
        final CameraRenderState camera = renderer.gameRenderState().levelRenderState.cameraRenderState;
        final float scale = (float) (Math.tan(Math.toRadians(renderer.mainCamera().getFov()) / 2) / Math.tan(Math.toRadians(camera.hudFov) / 2));
        // 手部和世界投影都包含行走与受击晃动。保留手臂摆动，抵消重复晃动并校正视场角。
        HAND_TO_VIEW.set(pose.last().pose())
                .rotateY((float) Math.toRadians((hands.yBob - hands.viewYRot) * 0.1f))
                .rotateX((float) Math.toRadians((hands.xBob - hands.viewXRot) * 0.1f))
                .invert().rotate(camera.orientation).scale(scale, scale, 1).mul(camera.viewRotationMatrix);
    }

    /** 场景比手部先提交，保存相机局部坐标以便转动视角时用当前朝向重建端点。 */
    protected static final class HandFocus {
        private final Vector3f left = new Vector3f();
        private final Vector3f right = new Vector3f();

        public HandFocus() {
        }

        public void capture(final PoseStack pose, final ItemDisplayContext context) {
            final Vector3f point = pose.last().pose().getTranslation(context.leftHand() ? this.left : this.right);
            HAND_TO_VIEW.transformPosition(point);
        }

        public Vec3 offset(final boolean leftHand) {
            final Vector3f point = new Vector3f(leftHand ? this.left : this.right);
            return new Vec3(Minecraft.getInstance().gameRenderer.mainCamera().rotation().transform(point));
        }
    }

    protected record Draw(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outline, FoilType foil) {
        public void centered(final ItemQuads part, final ItemDisplayContext context, final boolean glowing) {
            this.pose.pushPose();
            this.pose.translate(-0.5f, -0.5f, -0.5f);
            this.part(part, context, glowing ? LightCoordsUtil.FULL_BRIGHT : this.light);
            this.pose.popPose();
        }

        public void part(final ItemQuads part, final ItemDisplayContext context, final int light) {
            this.collector.submitItem(this.pose, context, light, this.overlay, this.outline,
                    ItemStackRenderState.LayerRenderState.EMPTY_TINTS, part, this.foil);
        }
    }

    /** 主体和部件一起烘焙，确保资源重载后手持物品与发射出的实体使用同一批纹理。 */
    public static final class Definition<T extends AnimatedItemModel<?>> implements UnbakedStandaloneModel<T> {
        public final Identifier item;
        public final StandaloneModelKey<T> key;
        private final Function<ModelBaker, T> factory;
        private final Identifier[] parts;

        public Definition(final Identifier item, final Function<ModelBaker, T> factory, final Identifier... parts) {
            this.item = item;
            this.key = new StandaloneModelKey<>(item::toString);
            this.factory = factory;
            this.parts = parts;
        }

        @Override
        public void resolveDependencies(final Resolver resolver) {
            resolver.markDependency(this.item.withPrefix("item/"));
            for (final Identifier part : this.parts) {
                resolver.markDependency(part);
            }
        }

        @Override
        public T bake(final ModelBaker baker, final ModelDebugName name) {
            return this.factory.apply(baker);
        }
    }
}
