package dev.simulated_team.simulated.config.client;

import dev.anvilcraft.lib.v2.config.CollapsibleObject;
import dev.anvilcraft.lib.v2.config.Comment;
import dev.anvilcraft.lib.v2.config.Config;
import dev.anvilcraft.lib.v2.config.ConfigScreenStyle;
import dev.simulated_team.simulated.config.client.block.SimBlockConfigs;
import dev.simulated_team.simulated.config.client.items.SimItemConfigs;
import net.neoforged.fml.config.ModConfig;

@Config(name = "simulated-client", type = ModConfig.Type.CLIENT, screenStyle = ConfigScreenStyle.SIDEBAR)
public class SimClient {
    @Comment("Settings of Simulated Items")
    @CollapsibleObject
    public SimItemConfigs itemConfig = new SimItemConfigs();

    @Comment("Settings of Simulated Blocks")
    @CollapsibleObject
    public SimBlockConfigs blockConfig = new SimBlockConfigs();
}
