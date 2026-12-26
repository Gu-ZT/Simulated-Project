package dev.simulated_team.simulated.content.blocks.redstone.redstone_accumulator;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import net.minecraft.world.level.block.Block;

public class RedstoneAccumulatorBlockStateGen {
    public static <P extends RedstoneAccumulatorBlock> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, P>, RegistrumBlockModelGenerator>> generate() {
        return () -> (ctx, prov) -> {};
    }
}
