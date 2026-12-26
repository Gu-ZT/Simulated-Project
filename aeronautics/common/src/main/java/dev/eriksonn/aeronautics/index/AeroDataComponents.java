package dev.eriksonn.aeronautics.index;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.content.components.Converter;
import dev.eriksonn.aeronautics.content.components.Levitating;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

public class AeroDataComponents {
	private static final DeferredRegister<DataComponentType<?>> REGISTRY = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Aeronautics.MOD_ID);

	public static final DataComponentType<Levitating> LEVITATING = create("levitating",
			builder -> builder.persistent(Levitating.CODEC));

	public static final DataComponentType<Converter> CONVERTER = create("converter",
			builder -> builder.persistent(Converter.CODEC));

	private static <T> DataComponentType<T> create(final String name, final UnaryOperator<DataComponentType.Builder<T>> builder) {
		final DataComponentType<T> type = builder.apply(DataComponentType.builder()).build();
		REGISTRY.register(name, () -> type);
		return type;
	}

	public static void init() {
	}

	public static void register(final IEventBus modEventBus) {
		REGISTRY.register(modEventBus);
	}

}
