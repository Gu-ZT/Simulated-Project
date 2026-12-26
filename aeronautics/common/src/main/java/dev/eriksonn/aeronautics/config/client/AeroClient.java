package dev.eriksonn.aeronautics.config.client;

import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import net.neoforged.fml.config.ModConfig;

@Config(name = "aeronautics-client", type = ModConfig.Type.CLIENT, screenStyle = ConfigScreenStyle.SIDEBAR)
public class AeroClient {
    @Comment("If the wiggly hot air effect inside of balloons should be rendered")
    public boolean enableHotAirRendering = true;
}
