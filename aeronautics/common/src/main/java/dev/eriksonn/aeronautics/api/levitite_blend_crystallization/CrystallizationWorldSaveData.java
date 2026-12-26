package dev.eriksonn.aeronautics.api.levitite_blend_crystallization;

import com.mojang.serialization.Codec;
import dev.eriksonn.aeronautics.Aeronautics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

public class CrystallizationWorldSaveData extends SavedData {
	public static final String ID = "aeronautics_levitite_data";

	public static final Codec<CrystallizationWorldSaveData> CODEC = CompoundTag.CODEC.xmap(
			CrystallizationWorldSaveData::fromTag,
			CrystallizationWorldSaveData::toTag
	);

	public static final SavedDataType<CrystallizationWorldSaveData> TYPE = new SavedDataType<>(
			Aeronautics.path(ID),
			CrystallizationWorldSaveData::new,
			CODEC
	);

	@Nullable
	private Level level;
	@Nullable
	private CompoundTag pendingTag;

	public CrystallizationWorldSaveData() {
	}

	private static CrystallizationWorldSaveData fromTag(final CompoundTag tag) {
		final CrystallizationWorldSaveData data = new CrystallizationWorldSaveData();
		data.pendingTag = tag.copy();
		return data;
	}

	private CompoundTag toTag() {
		final CompoundTag tag = new CompoundTag();
		if (this.level != null) {
			final ListTag list = new ListTag();
			LevititeCrystallizerManager.saveData(list, this.level);
			tag.put("Levitite Manager Data", list);
		} else if (this.pendingTag != null) {
			return this.pendingTag.copy();
		}
		return tag;
	}

	public static CrystallizationWorldSaveData get(final ServerLevel level) {
		final CrystallizationWorldSaveData data = level.getChunkSource().getDataStorage().computeIfAbsent(TYPE);
		if (data.level != level) {
			data.level = level;
			if (data.pendingTag != null) {
				LevititeCrystallizerManager.loadData(data.pendingTag, level);
				data.pendingTag = null;
			}
		}
		return data;
	}
}
