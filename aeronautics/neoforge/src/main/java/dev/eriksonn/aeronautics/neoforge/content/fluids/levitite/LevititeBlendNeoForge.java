package dev.eriksonn.aeronautics.neoforge.content.fluids.levitite;

import dev.eriksonn.aeronautics.api.levitite_blend_crystallization.LevititeBlendDummyInterface;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import java.util.function.Supplier;

public class LevititeBlendNeoForge extends BaseFlowingFluid implements LevititeBlendDummyInterface {
    public LevititeBlendNeoForge(final Fluid.Properties properties, final Supplier<? extends LiquidBlock> block) {
        super(properties, block);
    }

    @Override
    protected void tick(final ServerLevel level, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState blockState, final FluidState state) {
        super.tick(level, pos, blockState, state);
        LevititeBlendDummyInterface.super.levititeBlendTick(level, pos, state);
    }
}
