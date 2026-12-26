package dev.simulated_team.simulated.index;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.content.item_attributes.BlockBouncinessItemAttribute;
import dev.simulated_team.simulated.content.item_attributes.BlockFrictionItemAttribute;
import dev.simulated_team.simulated.content.item_attributes.BlockMassItemAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SimItemAttributeTypes {
	private static final DeferredRegister<ItemAttributeType> REGISTRY = DeferredRegister.create(CreateBuiltInRegistries.ITEM_ATTRIBUTE_TYPE, Simulated.MOD_ID);

	public static final DeferredHolder<ItemAttributeType, BlockMassItemAttribute.Type> BLOCK_MASS = REGISTRY.register("block_mass", BlockMassItemAttribute.Type::new);
	public static final DeferredHolder<ItemAttributeType, BlockFrictionItemAttribute.Type> BLOCK_FRICTION = REGISTRY.register("block_friction", BlockFrictionItemAttribute.Type::new);
	public static final DeferredHolder<ItemAttributeType, BlockBouncinessItemAttribute.Type> BLOCK_BOUNCINESS = REGISTRY.register("block_bounciness", BlockBouncinessItemAttribute.Type::new);

	public static void init() {
	}

	public static void register(final IEventBus modEventBus) {
		REGISTRY.register(modEventBus);
	}
}
