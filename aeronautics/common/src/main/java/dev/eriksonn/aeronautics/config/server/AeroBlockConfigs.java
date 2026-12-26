package dev.eriksonn.aeronautics.config.server;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class AeroBlockConfigs {
    @Comment("If Levitite Blend should break adjacent blocks with the appropriate tag")
    public boolean breakBlocksOnCrystallize = true;

    @Comment("The maximum hot air a Hot Air Burner can output")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int hotAirBurnerMaxHotAir = 500;

    @Comment("The maximum distance a Hot Air Burner is allowed to search to find a balloon")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int hotAirBurnerMaxRange = 80;

    @Comment("The maximum steam a Steam Vent can output")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int steamVentMaxHotAir = 5000;

    @Comment("The maximum distance a Steam Vent is allowed to search to find a balloon")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int steamVentMaxRange = 80;
}
