package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.map;

import com.mojang.serialization.Codec;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.Balloon;
import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.ServerBalloon;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class BalloonLevelSavedData extends SavedData {
    public static final String ID = "aeronautics_unloaded_balloons";
    public static final Codec<List<SavedBalloon>> LIST_CODEC = Codec.list(SavedBalloon.CODEC);
    public static final Codec<BalloonLevelSavedData> DATA_CODEC = LIST_CODEC
            .optionalFieldOf(ID, List.of())
            .codec()
            .xmap(BalloonLevelSavedData::fromList, BalloonLevelSavedData::toList);

    public static final SavedDataType<BalloonLevelSavedData> TYPE = new SavedDataType<>(
            Aeronautics.path(ID),
            BalloonLevelSavedData::new,
            DATA_CODEC
    );

    @Nullable
    private Level level;
    @Nullable
    private List<SavedBalloon> pendingBalloons;

    public BalloonLevelSavedData() {
    }

    private static BalloonLevelSavedData fromList(final List<SavedBalloon> balloons) {
        final BalloonLevelSavedData sd = new BalloonLevelSavedData();
        sd.pendingBalloons = balloons;
        return sd;
    }

    private List<SavedBalloon> toList() {
        if (this.level == null) {
            return this.pendingBalloons != null ? this.pendingBalloons : List.of();
        }
        final BalloonMap map = BalloonMap.MAP.get(this.level);
        final ObjectArrayList<SavedBalloon> list = new ObjectArrayList<>(map.getUnloadedBalloons());

        for (final Balloon balloon : map.getBalloons()) {
            list.add(BalloonMap.saveBalloon((ServerBalloon) balloon));
        }
        return list;
    }

    public static BalloonLevelSavedData get(final ServerLevel level) {
        final BalloonLevelSavedData data = level.getChunkSource().getDataStorage().computeIfAbsent(TYPE);
        if (data.level != level) {
            data.level = level;
            if (data.pendingBalloons != null) {
                BalloonMap.MAP.get(level).getUnloadedBalloons().addAll(data.pendingBalloons);
                data.pendingBalloons = null;
            }
        }
        return data;
    }
}
