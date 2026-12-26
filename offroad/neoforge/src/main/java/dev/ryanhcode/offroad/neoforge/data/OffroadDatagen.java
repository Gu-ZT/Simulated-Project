package dev.ryanhcode.offroad.neoforge.data;

import dev.ryanhcode.offroad.data.OffroadAdvancementTriggers;
import dev.ryanhcode.offroad.index.OffroadAdvancements;
import dev.ryanhcode.offroad.index.OffroadSoundEvents;
import dev.ryanhcode.offroad.index.OffroadTags;
import dev.ryanhcode.offroad.neoforge.index.OffroadSoundEventsNeoForge;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.concurrent.CompletableFuture;

public class OffroadDatagen {

    public static void gatherDataHighPriority(final GatherDataEvent.Server event) {
        OffroadTags.addGenerators();
    }

    public static void gatherServerData(final GatherDataEvent.Server event) {
        final CompletableFuture<HolderLookup.Provider> lookupProvider = event.registries();
        event.addProvider(output -> new OffroadAdvancements(output, lookupProvider));
    }

    public static void gatherClientData(final GatherDataEvent.Client event) {
        event.addProvider(OffroadSoundEvents.REGISTRY::getProvider);
    }

    public static void registerEvent(final RegisterEvent event) {
        event.register(Registries.SOUND_EVENT, OffroadSoundEventsNeoForge::register);

        if (event.getRegistry() == BuiltInRegistries.TRIGGER_TYPES) {
            OffroadAdvancements.init();
            OffroadAdvancementTriggers.register();
        }
    }
}
