package dev.simulated_team.simulated.config.client.items;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.simulated_team.simulated.client.BlockPropertiesTooltip;

public class SimItemConfigs {
    @Comment("When to display physics properties in block tooltips")
    public BlockPropertiesTooltip.Condition displayProperties = BlockPropertiesTooltip.Condition.GOGGLES;

    @Comment("The sensitivity of scrolling when holding a sub-level with the Creative Physics Staff")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float physicsStaffScrollSensitivity = 0.6f;

    @Comment("The sensitivity of rotation when holding a sub-level with the Creative Physics Staff")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float physicsStaffRotateSensitivity = 0.35f;

    @Comment("If ponders that have new additions should display the \"(New!)\" text")
    public boolean showNewPonderTag = true;
}
