package dev.simulated_team.simulated.index.neoforge;

import com.simibubi.create.foundation.utility.CreateLang;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.index.SimParticleTypes;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

public class SimParticleTypesImpl {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, Simulated.MOD_ID);

    public static void register(final IEventBus modEventBus) {
        for (final SimParticleTypes type : SimParticleTypes.values()) {
            final String name = CreateLang.asId(type.name());
            PARTICLE_TYPES.register(name, () -> {
                return type.get();
            });
        }

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            modEventBus.addListener(SimParticleTypesImpl::registerParticleProviders);
        }
        PARTICLE_TYPES.register(modEventBus);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @OnlyIn(Dist.CLIENT)
    public static void registerParticleProviders(final RegisterEvent event) {
        event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
            SimParticleTypes.registerClientParticles((x) -> {
                x.getTypeFactory().get().register((ParticleType) x.getObject(), helper);
            });
        });
    }
}
