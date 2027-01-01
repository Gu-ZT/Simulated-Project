package dev.simulated_team.simulated.content.entities.launched_plunger;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.entity.EntitySubLevelUtil;
import dev.ryanhcode.sable.api.physics.constraint.ConstraintJointAxis;
import dev.ryanhcode.sable.api.physics.constraint.PhysicsConstraintHandle;
import dev.ryanhcode.sable.api.physics.constraint.FreeConstraintConfiguration;
import dev.ryanhcode.sable.api.physics.force.ForceTotal;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.simulated_team.simulated.index.SimEntityDataSerializers;
import dev.simulated_team.simulated.index.SimItems;
import dev.simulated_team.simulated.index.SimSoundEvents;
import dev.simulated_team.simulated.mixin_interface.PlayerLaunchedPlungerExtension;
import dev.simulated_team.simulated.service.SimConfigService;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaterniond;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class LaunchedPlungerEntity extends ThrowableProjectile {

    public static final EntityDataAccessor<String> OTHER_PLUNGER = SynchedEntityData.defineId(LaunchedPlungerEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> OTHER_PLUNGER_ID = SynchedEntityData.defineId(LaunchedPlungerEntity.class, EntityDataSerializers.INT);

    public static final EntityDataAccessor<Direction> PLUNGED_DIRECTION = SynchedEntityData.defineId(LaunchedPlungerEntity.class, EntityDataSerializers.DIRECTION);
    public static final EntityDataAccessor<BlockPos> PLUNGED_BLOCK_POS = SynchedEntityData.defineId(LaunchedPlungerEntity.class, EntityDataSerializers.BLOCK_POS);
    public static final EntityDataAccessor<Boolean> IS_PLUNGED = SynchedEntityData.defineId(LaunchedPlungerEntity.class, EntityDataSerializers.BOOLEAN);

    public static final EntityDataAccessor<Boolean> IS_FIRST = SynchedEntityData.defineId(LaunchedPlungerEntity.class, EntityDataSerializers.BOOLEAN);

    public static final EntityDataAccessor<Vec3> TARGET_POS = SynchedEntityData.defineId(LaunchedPlungerEntity.class, SimEntityDataSerializers.VEC3);
    private static final int PAIR_RESTORE_TICKS = 100;
    private static final double CLIENT_VELOCITY_SMOOTHING_ALPHA = 0.7;
    private final float animationOffset = (float) (Math.random() * 50);
    private final ForceTotal forceTotal = new ForceTotal();
    private final ForceTotal otherForceTotal = new ForceTotal();
    private Vec3 previousClientPosition = Vec3.ZERO;
    private Vec3 previousClientSmoothedVelocity = Vec3.ZERO;
    private Vec3 clientSmoothedVelocity = Vec3.ZERO;
    private Vec3 prevTargetPos = Vec3.ZERO;
    private @Nullable LaunchedPlungerEntity cachedOtherPlunger;
    private int plungedTime = 0;
    private int missingPairTicks;
    private boolean addedToPlungerHandler = false;
    private @Nullable PhysicsConstraintHandle constraint;

    private static final ProjectileDeflection DEFLECTION = (projectile, entity, randomSource, hitPos) -> {
        Vec3 target = Vec3.ZERO;
        if (entity instanceof LaunchedPlungerEntity launchedPlungerEntity) {
            target = launchedPlungerEntity.getData(TARGET_POS);
            target = target.subtract(entity.position());
        }
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(0.8).add(target.normalize().scale(0.5f)));
    };

    public LaunchedPlungerEntity(final EntityType<? extends LaunchedPlungerEntity> entityType, final Level level) {
        super(entityType, level);
    }

    public static LaunchedPlungerEntity create(final EntityType<? extends LaunchedPlungerEntity> entityType, final Level world) {
        return new LaunchedPlungerEntity(entityType, world);
    }

    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        //client stuff
        builder.define(OTHER_PLUNGER_ID, -1);

        builder.define(TARGET_POS, Vec3.ZERO);
        builder.define(OTHER_PLUNGER, "");
        builder.define(PLUNGED_BLOCK_POS, BlockPos.ZERO);

        builder.define(IS_FIRST, Boolean.FALSE);

        builder.define(PLUNGED_DIRECTION, Direction.UP);
        builder.define(IS_PLUNGED, false);
    }

    @Override
    public void tick() {
        final Level level = this.level();
        if (!level.isClientSide() && !this.addedToPlungerHandler) {
            LaunchedPlungerServerHandler.addLaunchedPlunger(level, this);
            this.addedToPlungerHandler = true;
        }

        this.noPhysics = this.isPlunged();
        super.tick();
        if (this.isRemoved()) {
            return;
        }

        final @Nullable Entity owner = this.getOwner();
        if (level.isClientSide()) {
            if (owner instanceof final Player player) {
                this.updateLauncher(player, this.getData(IS_FIRST) && this.getData(OTHER_PLUNGER).isEmpty());
            }
        } else {
            final @Nullable LaunchedPlungerEntity other = this.getOther();
            final boolean paired = !this.getData(OTHER_PLUNGER).isEmpty();
            if (paired && (other == null || owner == null)) {
                // 主世界、子世界和玩家可能分批加载，按原版拴绳的恢复时限等待，期间保留连接点。
                if (++this.missingPairTicks > PAIR_RESTORE_TICKS) {
                    this.discard();
                    return;
                }
            } else {
                this.missingPairTicks = 0;
                final boolean putAway = !paired && owner instanceof final Player player && !player.isHolding(SimItems.PLUNGER_LAUNCHER.get());
                if (owner == null || putAway) {
                    this.discard();
                    return;
                }

                final Vec3 target = other != null ? other.position() : owner.position();
                final double range = SimConfigService.INSTANCE.server().equipment.maxPlungerLauncherRange;
                if (Sable.HELPER.distanceSquaredWithSubLevels(level, this.position(), target) > range * range) {
                    this.discard();
                    return;
                }
                this.setData(TARGET_POS, other != null ? other.getAttachmentPos() : Vec3.ZERO);
            }
        }

        if (this.isPlunged()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.lookAt(EntityAnchorArgument.Anchor.FEET, this.position().relative(this.getData(PLUNGED_DIRECTION), 0.05));
            this.plungedTime = Math.min(20, this.plungedTime + 1);

            final BlockPos plungedPos = this.getData(PLUNGED_BLOCK_POS);
            if (!level.isClientSide() && level.isLoaded(plungedPos) && level.getBlockState(plungedPos).isAir()) {
                final @Nullable SubLevel containing = Sable.HELPER.getContaining(this);
                if (containing != null) {
                    EntitySubLevelUtil.kickEntity(containing, this);
                }
                this.resetPlunged();
                level.playSound(null, this.getX(), this.getY(), this.getZ(), SimSoundEvents.PLUNGER_RELEASE.event(), SoundSource.PLAYERS, 1, 1);
            }
        } else {
            this.plungedTime = 0;
        }

        if (level.isClientSide()) {
            this.tickSmoothing();
        }
    }

    private void updateLauncher(final Player player, final boolean pending) {
        final PlayerLaunchedPlungerExtension launcher = (PlayerLaunchedPlungerExtension) player;
        if (pending) {
            launcher.simulated$setLaunchedPlunger(this);
        } else if (launcher.simulated$getLaunchedPlunger() == this) {
            launcher.simulated$setLaunchedPlunger(null);
        }
    }

    private void tickSmoothing() {
        final Vec3 movement = this.position().subtract(this.previousClientPosition);
        this.previousClientPosition = this.position();

        this.previousClientSmoothedVelocity = this.clientSmoothedVelocity;
        this.clientSmoothedVelocity = this.clientSmoothedVelocity.add(movement.subtract(this.clientSmoothedVelocity).scale(CLIENT_VELOCITY_SMOOTHING_ALPHA));
    }

    /**
     * @return local attachment point vector for this plunger
     */
    public Vec3 getAttachmentPos(final float partialTick) {
        Vec3 pos = this.getPosition(partialTick);

        if (this.isPlunged()) {
            pos = pos.add(Vec3.atLowerCornerOf(this.getData(PLUNGED_DIRECTION).getUnitVec3i()).scale(0.6));
        }

        return pos;
    }

    /**
     * @return local attachment point vector for this plunger
     */
    public Vec3 getAttachmentPos() {
        Vec3 pos = this.position();

        if (this.isPlunged()) {
            pos = pos.add(Vec3.atLowerCornerOf(this.getData(PLUNGED_DIRECTION).getUnitVec3i()).scale(0.6));
        }

        return pos;
    }

    public void physicsTick(final ServerSubLevel subLevel, final RigidBodyHandle handle, final double timeStep) {
        final @Nullable LaunchedPlungerEntity other = this.getOther();
        if (!this.isPlunged() || other == null || !other.isPlunged()) {
            return;
        }

        // 两端都在物理结构上时，两个端点都会收到回调，每对绳索只施力和建立约束一次。
        final @Nullable ServerSubLevel otherSubLevel = (ServerSubLevel) Sable.HELPER.getContaining(other);
        if (subLevel == otherSubLevel || (otherSubLevel != null && this.getId() < other.getId())) {
            return;
        }
        final @Nullable SubLevelPhysicsSystem physics = SubLevelPhysicsSystem.get(subLevel.getLevel());
        if (physics == null || subLevel.getMassTracker().isInvalid()
                || (otherSubLevel != null && otherSubLevel.getMassTracker().isInvalid())) {
            return;
        }

        final Vec3 start = this.getAttachmentPos();
        final Vec3 end = other.getAttachmentPos();
        final Vector3dc localStart = JOMLConversion.toJOML(start);
        final Vector3dc localEnd = JOMLConversion.toJOML(end);
        if (this.constraint == null || !this.constraint.isValid()) {
            final FreeConstraintConfiguration config = new FreeConstraintConfiguration(localStart, localEnd, new Quaterniond());
            this.constraint = physics.getPipeline().addConstraint(subLevel, otherSubLevel, config);
            if (this.constraint != null) {
                for (final ConstraintJointAxis axis : ConstraintJointAxis.LINEAR) {
                    this.constraint.setMotor(axis, 0, 0, 1, false, 50);
                }
                for (final ConstraintJointAxis axis : ConstraintJointAxis.ANGULAR) {
                    this.constraint.setMotor(axis, 0, 0, 0.25, false, 50);
                }
            }
        }

        final Vec3 worldStart = subLevel.logicalPose().transformPosition(start);
        final Vec3 worldEnd = otherSubLevel != null ? otherSubLevel.logicalPose().transformPosition(end) : end;
        final Vector3d force = JOMLConversion.toJOML(worldEnd.subtract(worldStart));
        final double maxLength = 12;
        if (force.lengthSquared() > maxLength * maxLength) {
            force.normalize(maxLength);
        }
        force.mul(40);
        if (force.lengthSquared() < 0.001 * 0.001) {
            return;
        }

        final Vector3d localForce = subLevel.logicalPose().transformNormalInverse(force, new Vector3d());
        double inverseNormalMass = subLevel.getMassTracker().getInverseNormalMass(localStart, localForce);
        final Vector3d otherForce = new Vector3d();
        if (otherSubLevel != null) {
            otherSubLevel.logicalPose().transformNormalInverse(force, otherForce);
            inverseNormalMass = Math.max(inverseNormalMass, otherSubLevel.getMassTracker().getInverseNormalMass(localEnd, otherForce));
        }

        final double scale = 0.07 * timeStep / inverseNormalMass;
        this.forceTotal.applyImpulseAtPoint(subLevel, localStart, localForce.mul(scale));
        handle.applyForcesAndReset(this.forceTotal);
        if (otherSubLevel != null) {
            this.otherForceTotal.applyImpulseAtPoint(otherSubLevel, localEnd, otherForce.mul(-scale));
            physics.getPhysicsHandle(otherSubLevel).applyForcesAndReset(this.otherForceTotal);
        }
    }

    @Override
    public Vec3 getLightProbePosition(final float partialTicks) {
        return this.getAttachmentPos(partialTicks);
    }

    @Override
    protected AABB makeBoundingBox(final Vec3 pos) {
        final AABB bb = this.getDimensions(this.getPose()).makeBoundingBox(pos);
        return bb.move(0.0, -bb.getYsize() / 2.0, 0.0);
    }

    private void removeConstraint() {
        if (this.constraint != null && this.constraint.isValid()) {
            this.constraint.remove();
        }
        this.constraint = null;
    }

    public int getPlungedTime() {
        return this.plungedTime;
    }

    public float getAnimationOffset() {
        return this.animationOffset;
    }

    @Override
    protected boolean canHitEntity(final Entity entity) {
        return false;
    }

    @Override
    protected double getDefaultGravity() {
        return this.isPlunged() ? 0 : super.getDefaultGravity();
    }

    @Override
    protected void onHitBlock(final BlockHitResult blockHitResult) {
        if (this.isPlunged()) {
            return;
        }
        super.onHitBlock(blockHitResult);
        this.noPhysics = true;
        this.setDeltaMovement(Vec3.ZERO);
        // 命中点已在方块所在的坐标系内，跨坐标系插值会把吸盘拉到结构外。
        this.snapTo(blockHitResult.getLocation().relative(blockHitResult.getDirection(), 0.05));
        this.setData(IS_PLUNGED, true);
        this.setData(PLUNGED_DIRECTION, blockHitResult.getDirection());
        this.setData(PLUNGED_BLOCK_POS, blockHitResult.getBlockPos().immutable());

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SimSoundEvents.PLUNGER_PLACE.event(), SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    @Override
    public void onRemoval(final RemovalReason reason) {
        super.onRemoval(reason);
        if (this.getOwner() instanceof final Player player) {
            this.updateLauncher(player, false);
        }
        if (this.level().isClientSide()) {
            return;
        }

        final @Nullable LaunchedPlungerEntity other = this.releasePairConstraint();
        LaunchedPlungerServerHandler.removeLaunchedPlunger(this.level(), this);
        this.addedToPlungerHandler = false;
        if (reason.shouldDestroy()) {
            this.playSound(SimSoundEvents.PLUNGER_RELEASE.event(), 1, 0.9f + 0.2f * this.level().getRandom().nextFloat());
            if (other != null) {
                other.discard();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        final String other = this.getData(OTHER_PLUNGER);
        if (!other.isEmpty()) output.store("OtherPlunger", UUIDUtil.CODEC, UUID.fromString(other));

        output.store("PlungedBlockPos", BlockPos.CODEC, this.getData(PLUNGED_BLOCK_POS));
        output.store("TargetPos", Vec3.CODEC, this.getData(TARGET_POS));
        output.store("PlungedDir", Direction.CODEC, this.getData(PLUNGED_DIRECTION));
        output.putBoolean("IsPlunged", this.getData(IS_PLUNGED));

        output.putBoolean("IsFirst", this.getData(IS_FIRST));

        super.addAdditionalSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setData(IS_PLUNGED, input.getBooleanOr("IsPlunged", false));

        this.setData(PLUNGED_DIRECTION, input.read("PlungedDir", Direction.CODEC).orElse(Direction.UP));
        this.setData(PLUNGED_BLOCK_POS, input.read("PlungedBlockPos", BlockPos.CODEC).orElse(BlockPos.ZERO));
        this.setData(TARGET_POS, input.read("TargetPos", Vec3.CODEC).orElse(Vec3.ZERO));

        this.setData(IS_FIRST, input.getBooleanOr("IsFirst", false));

        input.read("OtherPlunger", UUIDUtil.CODEC).ifPresent(uuid -> this.setData(OTHER_PLUNGER, uuid.toString()));

        super.readAdditionalSaveData(input);
    }

    private @Nullable LaunchedPlungerEntity releasePairConstraint() {
        // 约束只存放在其中一端，拆掉任一吸附点都要释放原连接。
        this.removeConstraint();
        final @Nullable LaunchedPlungerEntity other = this.getOther();
        if (other != null) {
            other.removeConstraint();
        }
        return other;
    }

    public void resetPlunged() {
        this.releasePairConstraint();
        this.setData(IS_PLUNGED, false);
        this.setData(PLUNGED_DIRECTION, Direction.UP);
        this.setData(PLUNGED_BLOCK_POS, BlockPos.ZERO);

        this.noPhysics = false;
    }

    @Override
    public ProjectileDeflection deflection(final Projectile projectile) {
        this.discard();
        return DEFLECTION;
    }

    @Override
    public boolean skipAttackInteraction(final Entity entity) {
        if (entity instanceof Player) {
            this.discard();
        }

        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 0;
    }

    @Override
    public @Nullable ItemStack getPickResult() {
        return null;
    }

    @Override
    public boolean isShiftKeyDown() {
        return true;
    }

    public @Nullable LaunchedPlungerEntity getOther() {
        final int id = this.getData(OTHER_PLUNGER_ID);
        if (this.cachedOtherPlunger != null && this.cachedOtherPlunger.getId() == id && this.cachedOtherPlunger.isAlive()) {
            return this.cachedOtherPlunger;
        }

        final @Nullable Entity other;
        if (this.level() instanceof final ServerLevel serverLevel) {
            final String uuid = this.getData(OTHER_PLUNGER);
            other = uuid.isEmpty() ? null : serverLevel.getEntity(UUID.fromString(uuid));
        } else {
            other = id == -1 ? null : this.level().getEntity(id);
        }
        this.cachedOtherPlunger = other instanceof final LaunchedPlungerEntity plunger && plunger.isAlive() ? plunger : null;
        if (!this.level().isClientSide()) {
            this.setData(OTHER_PLUNGER_ID, this.cachedOtherPlunger == null ? -1 : this.cachedOtherPlunger.getId());
        }
        return this.cachedOtherPlunger;
    }

    public void setOther(final @Nullable LaunchedPlungerEntity other) {
        this.cachedOtherPlunger = other;

        this.setData(OTHER_PLUNGER, other == null ? "" : other.getUUID().toString());
        this.setData(OTHER_PLUNGER_ID, other == null ? -1 : other.getId());
        this.setData(TARGET_POS, other == null ? Vec3.ZERO : other.getAttachmentPos());
    }

    public @NonNull Vec3 getTarget() {
        return this.getClientTarget(1);
    }

    public @NonNull Vec3 getClientTarget(final float pt) {
        if (this.level().isClientSide()) {
            if (this.firstTick) {
                this.prevTargetPos = this.getData(TARGET_POS);
            }

            return this.prevTargetPos = VecHelper.lerp(pt, this.prevTargetPos, this.getData(TARGET_POS));
        }

        return this.getData(TARGET_POS);
    }

    @Override
    public void load(final ValueInput input) {
        super.load(input);
        // 未配对的首发依赖玩家手中的发射器，已配对的绳索则需要保留所有者以便收回。
        if (this.getData(OTHER_PLUNGER).isEmpty()) {
            this.setOwner((Entity) null);
        }
    }

    public boolean isPlunged() {
        return this.getData(LaunchedPlungerEntity.IS_PLUNGED);
    }

    public <T> T getData(final EntityDataAccessor<T> accessor) {
        return this.entityData.get(accessor);
    }

    public <T> void setData(final EntityDataAccessor<T> accessor, final T value) {
        this.entityData.set(accessor, value);
    }

    public Vec3 getClientSmoothedVelocity(final float partialTicks) {
        return this.previousClientSmoothedVelocity.lerp(this.clientSmoothedVelocity, partialTicks);
    }
}
