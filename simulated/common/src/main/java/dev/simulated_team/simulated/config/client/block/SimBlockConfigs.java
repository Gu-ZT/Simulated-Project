package dev.simulated_team.simulated.config.client.block;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class SimBlockConfigs {
    @Comment("Offsets the Steering Wheel GUI on the X axis.")
    @BoundedDiscrete(min = -1000, max = 1000)
    public int steeringWheelXOffset = 0;

    @Comment("Offsets the Steering Wheel GUI on the Y axis.")
    @BoundedDiscrete(min = -1000, max = 1000)
    public int steeringWheelYOffset = 0;
}
