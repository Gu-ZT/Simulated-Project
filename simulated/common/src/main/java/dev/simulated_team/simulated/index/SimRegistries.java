package dev.simulated_team.simulated.index;

import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.client.BlockPropertiesTooltip;
import dev.simulated_team.simulated.content.blocks.nav_table.navigation_target.NavigationTarget;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class SimRegistries {
    public static class Keys {
        public static final ResourceKey<Registry<NavigationTarget>> NAVIGATION_TARGET = key("navigation_target");
        public static final ResourceKey<Registry<BlockPropertiesTooltip.Entry>> PROPERTY_TOOLTIP = key("property_tooltip");

        private static <T> ResourceKey<Registry<T>> key(final String name) {
            return ResourceKey.createRegistryKey(Simulated.path(name));
        }
    }

    public static final Registry<NavigationTarget> NAVIGATION_TARGET = new RegistryBuilder<>(Keys.NAVIGATION_TARGET).sync(true).create();
    public static final Registry<BlockPropertiesTooltip.Entry> PROPERTY_TOOLTIP = new RegistryBuilder<>(Keys.PROPERTY_TOOLTIP).create();

    public static void registerRegistries(final NewRegistryEvent event) {
        event.register(NAVIGATION_TARGET);
        event.register(PROPERTY_TOOLTIP);
    }

    public static void register() {}
}
