package dev.eriksonn.aeronautics.neoforge.service;

import com.simibubi.create.api.stress.BlockStressValues;
import dev.anvilcraft.lib.v2.config.ConfigManager;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.config.AeroConfig;
import dev.eriksonn.aeronautics.config.client.AeroClient;
import dev.eriksonn.aeronautics.config.server.AeroKinetics;
import dev.eriksonn.aeronautics.config.server.AeroServer;
import dev.eriksonn.aeronautics.config.server.AeroStress;
import net.neoforged.fml.ModContainer;

public class NeoForgeAeroConfigService implements AeroConfig {

    private static AeroServer server;
    private static AeroClient client;

    @Override
    public AeroServer getServerConfig() {
        return server;
    }

    @Override
    public AeroClient getClientConfig() {
        return client;
    }

    public static void register(final ModContainer container) {
        server = ConfigManager.register(Aeronautics.MOD_ID, AeroServer::new);
        client = ConfigManager.register(Aeronautics.MOD_ID, AeroClient::new);

        final AeroStress stress = AeroKinetics.STRESS_VALUES;
        BlockStressValues.IMPACTS.registerProvider(stress::getImpact);
        BlockStressValues.CAPACITIES.registerProvider(stress::getCapacity);
    }
}
