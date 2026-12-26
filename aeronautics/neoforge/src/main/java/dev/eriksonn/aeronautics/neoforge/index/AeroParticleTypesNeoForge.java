package dev.eriksonn.aeronautics.neoforge.index;

import com.simibubi.create.foundation.utility.CreateLang;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroParticleTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

public class AeroParticleTypesNeoForge {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, Aeronautics.MOD_ID);

    public static void registerEventListeners(final IEventBus modEventBus) {
        for (final AeroParticleTypes type : AeroParticleTypes.values()) {
            final String name = CreateLang.asId(type.name());
            PARTICLE_TYPES.register(name, type::get);
        }

        PARTICLE_TYPES.register(modEventBus);
    }

    public static void registerClientEventListeners(final IEventBus modEventBus) {
        modEventBus.addListener(AeroParticleTypesNeoForge::registerParticleProviders);
    }

    public static void registerParticleProviders(final RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper ->
                AeroParticleTypes.registerClientParticles(x -> {
                    //noinspection rawtypes,unchecked
                    x.getTypeFactory().get().register((ParticleType) x.getObject(), helper);
                })
        );
    }
}
