package dev.simulated_team.simulated.content.blocks.steering_wheel;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import net.minecraft.world.level.block.Block;

public class SteeringWheelGenerator {
    public <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> generate() {
        return () -> (ctx, prov) -> {};
    }
}
