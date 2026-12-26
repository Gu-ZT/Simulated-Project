package dev.eriksonn.aeronautics.index.client;

import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.api.CustomSituationalMusic;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class AeroClientRegistries {
	public static class Keys {
		public static final ResourceKey<Registry<CustomSituationalMusic>> CUSTOM_SITUATIONAL_MUSIC = key("custom_situational_music");

		private static <T> ResourceKey<Registry<T>> key(final String name) {
			return ResourceKey.createRegistryKey(Aeronautics.path(name));
		}
	}

	public static final Registry<CustomSituationalMusic> CUSTOM_SITUATIONAL_MUSIC_REGISTRY = new RegistryBuilder<>(Keys.CUSTOM_SITUATIONAL_MUSIC).create();
	public static final DeferredRegister<CustomSituationalMusic> CUSTOM_SITUATIONAL_MUSIC = DeferredRegister.create(CUSTOM_SITUATIONAL_MUSIC_REGISTRY, Aeronautics.MOD_ID);

	public static void registerRegistries(final NewRegistryEvent event) {
		event.register(CUSTOM_SITUATIONAL_MUSIC_REGISTRY);
	}

	public static void register(final IEventBus modEventBus) {
		CUSTOM_SITUATIONAL_MUSIC.register(modEventBus);
	}

	public static void init() {
	}
}
