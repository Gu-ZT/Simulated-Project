package dev.eriksonn.aeronautics.neoforge.content.fluids.levitite;

import dev.eriksonn.aeronautics.api.levitite_blend_crystallization.LevititeBlendDummyInterface;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import java.util.function.Supplier;

public class LevititeBlendNeoForge extends BaseFlowingFluid implements LevititeBlendDummyInterface {
    public LevititeBlendNeoForge(final Fluid.Properties properties, final Supplier<? extends LiquidBlock> block) {
        super(properties, block);
    }

    @Override
    public void tick(final ServerLevel level, final BlockPos pos, final BlockState blockState, final FluidState state) {
        super.tick(level, pos, blockState, state);
        LevititeBlendDummyInterface.super.levititeBlendTick(level, pos, state);
    }

    @Override
    protected int getSlopeFindDistance(final LevelReader level) {
        return 3;
    }

    @Override
    protected int getDropOff(final LevelReader level) {
        return 2;
    }

    @Override
    public int getTickDelay(final LevelReader level) {
        return 25;
    }

    @Override
    public boolean move(final LivingEntity entity, final Vec3 movementVector, double gravity) {
        final double originalY = entity.getY();
        final boolean falling = entity.getDeltaMovement().y < 0;
        final double fluidHeight = this.computeImmersionHeight(entity);
        if (!entity.isCrouching()) {
            // Reduce effective gravity based on immersion in Levitite Blend down to 0
            gravity = Math.clamp(gravity * (1.0 - fluidHeight), 0.0, gravity);
        }
        entity.moveRelative(0.02F, movementVector);
        entity.move(MoverType.SELF, entity.getDeltaMovement());
        if (fluidHeight <= entity.getFluidJumpThreshold()) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.5, 0.7F, 0.5));
            entity.setDeltaMovement(entity.getFluidFallingAdjustedMovement(gravity, falling, entity.getDeltaMovement()));
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.5));
        }

        if (gravity != 0.0) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, -gravity / 4.0, 0.0));
        }

        final Vec3 interV = entity.getDeltaMovement();
        if (entity.horizontalCollision && entity.isFree(interV.x, interV.y + 0.6F - entity.getY() + originalY, interV.z)) {
            entity.setDeltaMovement(interV.x, 0.3F, interV.z);
        }
        return true;
    }

    private double computeImmersionHeight(final LivingEntity entity) {
        final Level level = entity.level();
        final AABB box = entity.getBoundingBox().deflate(0.001);
        final int minX = Mth.floor(box.minX);
        final int maxX = Mth.ceil(box.maxX);
        final int minY = Mth.floor(box.minY);
        final int maxY = Mth.ceil(box.maxY);
        final int minZ = Mth.floor(box.minZ);
        final int maxZ = Mth.ceil(box.maxZ);
        double maxHeight = 0.0;
        final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = minZ; z < maxZ; z++) {
                    cursor.set(x, y, z);
                    final FluidState state = level.getFluidState(cursor);
                    if (state.is(this)) {
                        final double surfaceY = y + state.getHeight(level, cursor);
                        if (surfaceY >= box.minY) {
                            maxHeight = Math.max(maxHeight, surfaceY - box.minY);
                        }
                    }
                }
            }
        }
        return maxHeight;
    }
}
