package dev.eriksonn.aeronautics.index;

import dev.eriksonn.aeronautics.Aeronautics;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;
import java.util.Map;

public class AeroArmorMaterials {
	public static final ResourceKey<EquipmentAsset> AVIATORS_GOGGLES_ASSET =
			ResourceKey.create(EquipmentAssets.ROOT_ID, Aeronautics.path("aviators_goggles"));

	public static final ArmorMaterial AVIATORS_GOGGLES = new ArmorMaterial(
			5,
			new EnumMap<>(Map.of(ArmorType.HELMET, 1)),
			15,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			0.0f,
			0.0f,
			ItemTags.REPAIRS_LEATHER_ARMOR,
			AVIATORS_GOGGLES_ASSET
	);

	public static void init() {}
}
