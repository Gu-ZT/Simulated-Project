package dev.eriksonn.aeronautics.config.server;

import dev.anvilcraft.lib.v2.registrum.builders.BlockBuilder;
import dev.anvilcraft.lib.v2.util.nullness.NonNullUnaryOperator;
import dev.eriksonn.aeronautics.Aeronautics;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.function.DoubleSupplier;

public class AeroStress {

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
            assertFromAeronautics(builder);
            DEFAULT_IMPACTS.put(Aeronautics.path(builder.getName()), value);
            return builder;
        };
    }

    public static <B extends Block, P> NonNullUnaryOperator<BlockBuilder<B, P>> setCapacity(final double value) {
        return (builder) -> {
            assertFromAeronautics(builder);
            DEFAULT_CAPACITIES.put(Aeronautics.path(builder.getName()), value);
            return builder;
        };
    }

    private static void assertFromAeronautics(final BlockBuilder<?, ?> builder) {
        if (!builder.getOwner().getModid().equals("aeronautics")) {
            throw new IllegalStateException("Non-Aeronautics blocks cannot be added to Aeronautics's config.");
        }
    }
}
