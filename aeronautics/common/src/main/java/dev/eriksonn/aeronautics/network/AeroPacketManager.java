package dev.eriksonn.aeronautics.network;

import dev.anvilcraft.lib.v2.network.register.NetworkRegistrar;
import dev.eriksonn.aeronautics.Aeronautics;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class AeroPacketManager {
    public static void init() {
        // Registration is performed automatically on RegisterPayloadHandlersEvent via AnvilLib NetworkRegistrar.
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        NetworkRegistrar.register(event.registrar("1"), Aeronautics.MOD_ID);
    }
}
