package dev.ryanhcode.offroad.neoforge;


import dev.ryanhcode.offroad.Offroad;
import dev.ryanhcode.offroad.data.OffroadTags;
import dev.ryanhcode.offroad.events.OffroadCommonEvents;
import dev.ryanhcode.offroad.index.OffroadContraptionTypes;
import dev.ryanhcode.offroad.index.OffroadDataComponents;
import dev.ryanhcode.offroad.index.OffroadSoundEvents;
import dev.ryanhcode.offroad.neoforge.data.OffroadDatagen;
import dev.ryanhcode.offroad.neoforge.service.NeoForgeOffroadConfigService;
import dev.ryanhcode.offroad.network.OffroadPacketManager;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(Offroad.MOD_ID)
public class OffroadNeoForge {
    public OffroadNeoForge(final IEventBus modBus, final ModContainer modContainer) {
        this.modBusRegistry(modBus);
        this.listenCommonEvents(NeoForge.EVENT_BUS);

        Offroad.init();

        NeoForgeOffroadConfigService.register(modContainer);
    }

    private void listenCommonEvents(final IEventBus eventBus) {

    }

    private void modBusRegistry(final IEventBus modBus) {
        modBus.addListener(OffroadNeoForge::init);
        modBus.addListener(EventPriority.HIGHEST, OffroadDatagen::gatherDataHighPriority);
        modBus.addListener(EventPriority.LOWEST, OffroadDatagen::gatherServerData);
        modBus.addListener(EventPriority.LOWEST, OffroadDatagen::gatherClientData);
        modBus.addListener(OffroadDatagen::registerEvent);
        modBus.addListener((ModifyDefaultComponentsEvent event) -> OffroadCommonEvents.modifyDefaultComponents((itemLike, patchConsumer) ->
                event.modify(itemLike, (builder, registries, item) -> {
                    final DataComponentPatch.Builder patchBuilder = DataComponentPatch.builder();
                    patchConsumer.accept(patchBuilder);
                    final DataComponentPatch.SplitResult split = patchBuilder.build().split();
                    builder.addAll(split.added());
                    for (final DataComponentType<?> removedType : split.removed()) {
                        setComponentUnchecked(builder, removedType, null);
                    }
                })
        ));
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post event) -> OffroadCommonEvents.tickLevelEvent(event.getLevel()));

        modBus.addListener((final GatherDataEvent.Server event) -> OffroadTags.addGenerators());

        Offroad.getRegistrate().registerEventListeners(modBus);
        modBus.addListener(OffroadPacketManager::register);
        OffroadContraptionTypes.register(modBus);
        OffroadDataComponents.register(modBus);
        OffroadSoundEvents.REGISTRY.register(modBus);
    }

    private static void init(final FMLCommonSetupEvent event) {

    }

    @SuppressWarnings("unchecked")
    private static <T> void setComponentUnchecked(final DataComponentMap.Builder builder, final DataComponentType<T> type, final Object value) {
        builder.set(type, (T) value);
    }
}
