package dev.simulated_team.simulated.config.server.physics;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class SimPhysics {
    @Comment("The maximum force two magnets will apply towards each other")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float redstoneMagnetStrength = 1000f;

    @Comment("The maximum force two docking connectors will apply towards each other")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float dockingConnectorStrength = 1000f;

    @Comment("Limit for linear acceleration for a magnet pair")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float redstoneMagnetLinearAccelerationClamping = 500f;

    @Comment("Limit for angular acceleration for a magnet pair")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float redstoneMagnetAngularAccelerationClamping = 50f;

    @Comment("Limit for linear acceleration for a docking connector pair")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float dockingConnectorLinearAccelerationClamping = 500f;

    @Comment("Limit for angular acceleration for a docking connector pair")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float dockingConnectorAngularAccelerationClamping = 50f;

    @Comment("The stiffness of locked swivel bearing joints")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float swivelBearingStiffness = 1600.0f;

    @Comment("The friction / damping of unlocked swivel bearing joints")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float swivelBearingFriction = 0.3f;

    @Comment("The damping of locked swivel bearing joints")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float swivelBearingDamping = 40.0f;

    @Comment("The angle tolerance in degrees for docking connectors to link")
    @BoundedDiscrete(min = 0.0, max = 365.0)
    public float dockingConnectorAngleTolerance = 20.0f;

    @Comment("The distance tolerance in blocks for docking connectors to link")
    @BoundedDiscrete(min = 0.0, max = 4.0)
    public float dockingConnectorDistanceTolerance = 0.5f;

    @Comment("The maximum force handles are allowed to apply to the contraption they are attached to")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float handleMaxForce = 120.0f;

    @Comment("The linear stiffness of the joint motors used to hold sub-levels by the Creative Physics Staff")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float physicsStaffLinearStiffness = 2650.0f;

    @Comment("The linear damping of the joint motors used to hold sub-levels by the Creative Physics Staff")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float physicsStaffLinearDamping = 125.0f;

    @Comment("The angular stiffness of the joint motors used to hold sub-levels by the Creative Physics Staff")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float physicsStaffAngularStiffness = 10000.0f;

    @Comment("The angular damping of the joint motors used to hold sub-levels by the Creative Physics Staff")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float physicsStaffAngularDamping = 850.0f;
}
