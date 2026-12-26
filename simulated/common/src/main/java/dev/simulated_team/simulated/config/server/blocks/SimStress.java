package dev.simulated_team.simulated.config.server.blocks;

import dev.anvilcraft.lib.v2.registrum.builders.BlockBuilder;
import dev.anvilcraft.lib.v2.util.nullness.NonNullUnaryOperator;
import dev.simulated_team.simulated.Simulated;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.function.DoubleSupplier;

public class SimStress {

    private static final Object2DoubleMap<Identifier> DEFAULT_IMPACTS = new Object2DoubleOpenHashMap<>();
    private static final Object2DoubleMap<Identifier> DEFAULT_CAPACITIES = new Object2DoubleOpenHashMap<>();

    @Nullable
    public DoubleSupplier getImpact(final Block block) {
        final Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return DEFAULT_IMPACTS.containsKey(id) ? () -> DEFAULT_IMPACTS.getDouble(id) : null;
    }

    @Nullable
    public DoubleSupplier getCapacity(final Block block) {
        final Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        return DEFAULT_CAPACITIES.containsKey(id) ? () -> DEFAULT_CAPACITIES.getDouble(id) : null;
    }

    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setNoImpact() {
        return setImpact(0.0F);
    }

    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setImpact(final double value) {
        return (builder) -> {
            assertFromSimulated(builder);
            DEFAULT_IMPACTS.put(Simulated.path(builder.getName()), value);
            return builder;
        };
    }

    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setCapacity(final double value) {
        return (builder) -> {
            assertFromSimulated(builder);
            DEFAULT_CAPACITIES.put(Simulated.path(builder.getName()), value);
            return builder;
        };
    }

    private static void assertFromSimulated(final BlockBuilder<?, ?> builder) {
        if (!builder.getOwner().getModid().equals("simulated")) {
            throw new IllegalStateException("Non-Simulated blocks cannot be added to Simulated's config.");
        }
    }
}
