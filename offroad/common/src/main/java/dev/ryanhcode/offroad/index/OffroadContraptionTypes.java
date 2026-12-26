package dev.ryanhcode.offroad.index;

import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.Contraption;
import dev.ryanhcode.offroad.Offroad;
import dev.ryanhcode.offroad.content.contraptions.borehead_contraption.BoreheadBearingContraption;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class OffroadContraptionTypes {

    private static final DeferredRegister<ContraptionType> OFFROAD_CONTRAPTION_TYPES_REGISTRY = DeferredRegister.create(CreateBuiltInRegistries.CONTRAPTION_TYPE, Offroad.MOD_ID);

    public static final DeferredHolder<ContraptionType, ContraptionType> BOREHEAD_CONTRAPTION_TYPE = register("borehead_contraption", BoreheadBearingContraption::new);

    private static DeferredHolder<ContraptionType, ContraptionType> register(String name, Supplier<? extends Contraption> factory) {
        return OFFROAD_CONTRAPTION_TYPES_REGISTRY.register(name, () -> new ContraptionType(factory));
    }

    public static void init() {}

    public static void register(final IEventBus modEventBus) {
        OFFROAD_CONTRAPTION_TYPES_REGISTRY.register(modEventBus);
    }

}
