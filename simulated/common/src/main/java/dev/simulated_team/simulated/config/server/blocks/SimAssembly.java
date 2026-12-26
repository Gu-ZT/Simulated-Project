package dev.simulated_team.simulated.config.server.blocks;

import dev.anvilcraft.lib.v2.config.BoundedDiscrete;
import dev.anvilcraft.lib.v2.config.Comment;

public class SimAssembly {
    @Comment("Maximum amount of blocks in a structure assemble-able by Physics Assemblers, Swivel Bearings, or other means.")
    @BoundedDiscrete(min = 1, max = Integer.MAX_VALUE)
    public int maxBlocksMoved = 128_000;

    @Comment("Maximum range in blocks which honey glue may initially be placed")
    @BoundedDiscrete(min = 1, max = Integer.MAX_VALUE)
    public int honeyGlueRange = 48;

    @Comment("Maximum range in blocks which merging glue may be placed by items such as slime balls")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float mergingGlueRange = 4.0f;

    @Comment("The amount of ticks that disassembly alignment is allowed to take before failing.")
    @BoundedDiscrete(min = 5, max = Integer.MAX_VALUE)
    public int maxDisassemblyTicks = 20;

    @Comment("The maximum amount of degrees a Simulated Contraption is allowed to be tilted to fully disassemble")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float disassemblyDegreeTolerance = 4.0f;

    @Comment("The maximum velocity a Simulated Contraption is allowed to disassemble at in m/s")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float disassemblyMaxVelocity = 5.0f;

    @Comment("The maximum angular velocity a Simulated Contraption is allowed to disassemble at in rad/s")
    @BoundedDiscrete(min = 0.0, max = Float.MAX_VALUE)
    public float disassemblyMaxAngularVelocity = (float) (Math.PI / 2.0);

    @Comment("Disallow disassembly of Simulated Contraptions in mid-air, requiring them to be within a few chunk sections of terrain")
    public boolean disallowMidAirDisassembly = true;

    @Comment("Whether only the original Physics Assembler can disassemble the Sub-Level it assembled. Disabling allows *ALL* Physics Assemblers to disassemble any Sub-Level")
    public boolean primaryDisassembly = false;
}
