package dev.eriksonn.aeronautics.config.server;

import dev.anvilcraft.lib.v2.config.CollapsibleObject;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import net.neoforged.fml.config.ModConfig;

@Config(name = "aeronautics-server", type = ModConfig.Type.SYNCED, screenStyle = ConfigScreenStyle.SIDEBAR)
public class AeroServer {
    @Comment("Parameters related to the physics of Aeronautics blocks")
    @CollapsibleObject
    public AeroPhysics physics = new AeroPhysics();

    @Comment("Parameters and abilities of Aeronautics Blocks")
    @CollapsibleObject
    public AeroBlockConfigs blocks = new AeroBlockConfigs();
}
