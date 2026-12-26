package dev.ryanhcode.offroad.config.server;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class OffroadBlockConfigs {
    @Comment("The block gathering search radius of the borehead bearing")
    @BoundedDiscrete(min = 0.0, max = 10.0)
    public float boreheadBearingSearchRadius = 1.5f;

    @Comment("The amount of ticks it takes for the borehead bearing to recover from an item stall")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int boreheadBearingStallRecoveryTicks = 10;

    @Comment("Whether the borehead bearing should stall when it doesn't have enough room to accept a mined block")
    public boolean boreheadBearingStallingEnabled = true;

    @Comment("The divisor used to determine the max speed of the attached borehead contraption")
    @BoundedDiscrete(min = 1.0, max = Float.MAX_VALUE)
    public float boreheadBearingRotationDivisor = 4.0f;
}
