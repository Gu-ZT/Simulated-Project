package dev.ryanhcode.offroad.config.server;

import dev.anvilcraft.lib.v2.config.CollapsibleObject;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import net.neoforged.fml.config.ModConfig;

@Config(name = "offroad-server", type = ModConfig.Type.SYNCED, screenStyle = ConfigScreenStyle.SIDEBAR)
public class OffroadServer {
    @Comment("Parameters and abilities of Offroad Blocks")
    @CollapsibleObject
    public OffroadBlockConfigs blocks = new OffroadBlockConfigs();
}
