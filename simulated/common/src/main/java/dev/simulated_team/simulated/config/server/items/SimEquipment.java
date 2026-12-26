package dev.simulated_team.simulated.config.server.items;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class SimEquipment {
    @Comment("Amount of free Plunger Launcher shots provided by one filled Backtank. Set to 0 makes Plunger Launchers unbreakable")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int maxPlungerLauncherShots = 100;

    @Comment("The max range that launched plungers can be from each other")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int maxPlungerLauncherRange = 64;
}
