package dev.simulated_team.simulated.config.server;

import dev.anvilcraft.lib.v2.config.CollapsibleObject;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import dev.simulated_team.simulated.config.server.blocks.SimAssembly;
import dev.simulated_team.simulated.config.server.blocks.SimBlockConfigs;
import dev.simulated_team.simulated.config.server.blocks.SimKinetics;
import dev.simulated_team.simulated.config.server.items.SimEquipment;
import dev.simulated_team.simulated.config.server.physics.SimPhysics;
import net.neoforged.fml.config.ModConfig;

@Config(name = "simulated-server", type = ModConfig.Type.SYNCED, screenStyle = ConfigScreenStyle.SIDEBAR)
public class SimServer {
    public static final SimKinetics KINETICS = new SimKinetics();

    @Comment("Settings for sub-level assembly")
    @CollapsibleObject
    public SimAssembly assembly = new SimAssembly();

    @Comment("Parameters related to the physics of Simulated Contraptions")
    @CollapsibleObject
    public SimPhysics physics = new SimPhysics();

    @Comment("Parameters and abilities of Simulated Blocks")
    @CollapsibleObject
    public SimBlockConfigs blocks = new SimBlockConfigs();

    @Comment("Equipment and gadgets added by Simulated")
    @CollapsibleObject
    public SimEquipment equipment = new SimEquipment();
}
