package dev.ryanhcode.offroad.neoforge.service;

import com.simibubi.create.api.stress.BlockStressValues;
import dev.anvilcraft.lib.v2.config.ConfigManager;
import dev.ryanhcode.offroad.Offroad;
import dev.ryanhcode.offroad.config.OffroadConfig;
import dev.ryanhcode.offroad.config.client.OffroadClientConfig;
import dev.ryanhcode.offroad.config.server.OffroadKinetics;
import dev.ryanhcode.offroad.config.server.OffroadServer;
import dev.ryanhcode.offroad.config.server.OffroadStress;
import net.neoforged.fml.ModContainer;

public class NeoForgeOffroadConfigService implements OffroadConfig {

    private static OffroadServer server;
    private static OffroadClientConfig client;

    @Override
    public OffroadServer getServerConfig() {
        return server;
    }

    @Override
    public OffroadClientConfig getClientConfig() {
        return client;
    }

    public static void register(final ModContainer container) {
        server = ConfigManager.register(Offroad.MOD_ID, OffroadServer::new);
        client = ConfigManager.register(Offroad.MOD_ID, OffroadClientConfig::new);

        final OffroadStress stress = OffroadKinetics.STRESS_VALUES;
        BlockStressValues.IMPACTS.registerProvider(stress::getImpact);
        BlockStressValues.CAPACITIES.registerProvider(stress::getCapacity);
    }
}
