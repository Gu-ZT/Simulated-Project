package dev.eriksonn.aeronautics.index;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.api.levitite_blend_crystallization.CrystalPropagationContext;
import dev.eriksonn.aeronautics.content.blocks.hot_air.lifting_gas.LiftingGasType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class AeroRegistries {
    public static class Keys {
        public static final ResourceKey<Registry<LiftingGasType>> LIFTING_GAS_TYPE = key("lifting_gas_type");
        public static final ResourceKey<Registry<CrystalPropagationContext>> LEVITITE_CRYSTAL_PROPAGATION_CONTEXT = key("levitite_crystal_propagation_context");

        private static <T> ResourceKey<Registry<T>> key(final String name) {
            return ResourceKey.createRegistryKey(Aeronautics.path(name));
        }
    }

    public static final Registry<LiftingGasType> LIFTING_GAS_TYPE_REGISTRY = new RegistryBuilder<>(Keys.LIFTING_GAS_TYPE).sync(true).create();
    public static final Registry<CrystalPropagationContext> LEVITITE_CRYSTAL_PROPAGATION_CONTEXT_REGISTRY = new RegistryBuilder<>(Keys.LEVITITE_CRYSTAL_PROPAGATION_CONTEXT).create();

    public static final DeferredRegister<LiftingGasType> LIFTING_GAS_TYPE = DeferredRegister.create(LIFTING_GAS_TYPE_REGISTRY, Aeronautics.MOD_ID);
    public static final DeferredRegister<CrystalPropagationContext> LEVITITE_CRYSTAL_PROPAGATION_CONTEXT = DeferredRegister.create(LEVITITE_CRYSTAL_PROPAGATION_CONTEXT_REGISTRY, Aeronautics.MOD_ID);

    public static void registerRegistries(final NewRegistryEvent event) {
        event.register(LIFTING_GAS_TYPE_REGISTRY);
        event.register(LEVITITE_CRYSTAL_PROPAGATION_CONTEXT_REGISTRY);
    }

    public static void register(final IEventBus modEventBus) {
        LIFTING_GAS_TYPE.register(modEventBus);
        LEVITITE_CRYSTAL_PROPAGATION_CONTEXT.register(modEventBus);
    }

    public static void init() {
        // no-op, for JIT
    }
}
