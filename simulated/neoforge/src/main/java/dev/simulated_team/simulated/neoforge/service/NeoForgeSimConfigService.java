package dev.simulated_team.simulated.neoforge.service;

import com.simibubi.create.api.stress.BlockStressValues;
import dev.anvilcraft.lib.v2.config.ConfigManager;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.config.client.SimClient;
import dev.simulated_team.simulated.config.server.SimServer;
import dev.simulated_team.simulated.config.server.blocks.SimKinetics;
import dev.simulated_team.simulated.config.server.blocks.SimStress;
import dev.simulated_team.simulated.service.SimConfigService;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;

public class NeoForgeSimConfigService implements SimConfigService {

    private static SimServer server;
    private static SimClient client;

    @Override
    public boolean serverLoaded() {
        return server != null;
    }

    @Override
    public boolean clientLoaded() {
        return client != null;
    }

    @Override
    public SimServer server() {
        return server;
    }

    @Override
    public SimClient client() {
        return client;
    }

    public static void registerCommon() {
        server = new SimServer();
        client = new SimClient();
    }

    public static void register(final ModLoadingContext context, final ModContainer container) {
        server = ConfigManager.register(Simulated.MOD_ID, SimServer::new);
        client = ConfigManager.register(Simulated.MOD_ID, SimClient::new);

        final SimStress stress = SimKinetics.STRESS_VALUES;
        BlockStressValues.IMPACTS.registerProvider(stress::getImpact);
        BlockStressValues.CAPACITIES.registerProvider(stress::getCapacity);
    }
}
