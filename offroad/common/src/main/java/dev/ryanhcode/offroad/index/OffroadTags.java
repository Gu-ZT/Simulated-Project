package dev.ryanhcode.offroad.index;

import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumItemTagsProvider;
import dev.anvilcraft.lib.v2.registrum.providers.RegistrumTagsProvider;
import dev.ryanhcode.offroad.Offroad;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class OffroadTags {
	public static void addGenerators() {
		Offroad.getRegistrate().addDataGenerator(ProviderType.BLOCK_TAGS, BlockTags::genBlockTags);
		Offroad.getRegistrate().addDataGenerator(ProviderType.ITEM_TAGS, ItemTags::genItemTags);
	}

	public static class BlockTags {
		private static TagKey<Block> create(final String path) {
			return TagKey.create(Registries.BLOCK, Offroad.path(path));
		}

		private static void genBlockTags(final RegistrumTagsProvider.IntrinsicImpl<Block> prov) {
		}
	}

	public static class ItemTags {
		private static TagKey<Item> create(final String path) {
			return TagKey.create(Registries.ITEM, Offroad.path(path));
		}

		public static void genItemTags(final RegistrumItemTagsProvider prov) {
		}
	}
}
