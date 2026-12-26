package dev.eriksonn.aeronautics.config.server;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class AeroPhysics {
    @Comment("The recoil magnitude used whenever the Mounted Potato Cannon shoots")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float mountedPotatoCannonMagnitude = 0.2f;

    @Comment("Thrust scaling for Propeller Bearings")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float propellerBearingThrust = 0.2f;

    @Comment("Airflow scaling for Propeller Bearings")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float propellerBearingAirflowMult = 0.05f;

    @Comment("Thrust scaling for Wooden Propellers")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float woodenPropellerThrust = 1.0f;

    @Comment("Airflow scaling for Wooden Propellers")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float woodenPropellerAirflow = 0.1f;

    @Comment("Thrust scaling for Andesite Propellers")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float andesitePropellerThrust = 1.0f;

    @Comment("Airflow scaling for Andesite Propellers")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float andesitePropellerAirflow = 0.1f;

    @Comment("Thrust scaling for Smart Propellers")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float smartPropellerThrust = 1.0f;

    @Comment("Airflow scaling for Smart Propellers")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float smartPropellerAirflow = 0.1f;

    @Comment("kpg lifted per cubic meter of Hot Air")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float hotAirStrength = 1.5f;

    @Comment("kpg lifted per cubic meter of Steam")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float steamStrength = 1.5f;
}
