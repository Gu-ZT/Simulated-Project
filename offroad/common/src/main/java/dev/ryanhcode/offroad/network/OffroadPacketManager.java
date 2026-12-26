package dev.ryanhcode.offroad.network;

import dev.anvilcraft.lib.v2.network.register.NetworkRegistrar;
import dev.ryanhcode.offroad.Offroad;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class OffroadPacketManager {
    public static void init() {
        // Registration is performed automatically on RegisterPayloadHandlersEvent via AnvilLib NetworkRegistrar.
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        NetworkRegistrar.register(event.registrar("1"), Offroad.MOD_ID);
    }
}
