package dev.simulated_team.simulated.data.neoforge;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.content.blocks.auger_shaft.AugerShaftBlock;
import net.minecraft.world.level.block.Block;

public class AugerShaftGen {

    public static <P extends AugerShaftBlock> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, P>, RegistrumBlockModelGenerator>> generate(
            final String name, final boolean cog) {
        return () -> (c, p) -> {};
    }
}
