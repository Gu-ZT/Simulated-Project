package dev.simulated_team.simulated.config.server.blocks;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class SimBlockConfigs {
    @Comment("Maximum range for the Optical Sensor")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int opticalSensorRange = 15;

    @Comment("Maximum range for the Laser Pointer")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int laserPointerRange = 100;

    @Comment("Maximum range for rope connections")
    @BoundedDiscrete(min = 0.0, max = 1000.0)
    public float maxRopeRange = 40f;

    @Comment("Maximum percent the rope mounted on a Rope Winch is allowed to stretch before not accepting input")
    @BoundedDiscrete(min = 0.0, max = 100.0)
    public float maxRopeStretchAllowed = 25f;

    @Comment("Steepest angle at which a rope can be grabbed onto using a wrench in degrees")
    @BoundedDiscrete(min = 0.0, max = 90.0)
    public float maxRopeZiplineAngle = 85f;

    @Comment("The maximum RPM a Swivel Bearing is allowed to rotate at")
    @BoundedDiscrete(min = 0.0, max = 256.0)
    public float maxSwivelBearingSpeed = 96f;

    @Comment("The maximum FE capacity of Docking Connectors")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int dockingConnectorFECapacity = 10000;

    @Comment("The maximum FE/t throughput of Docking Connectors")
    @BoundedDiscrete(min = 0, max = Integer.MAX_VALUE)
    public int dockingConnectorFEThroughput = 10000;
}
