package dev.eriksonn.aeronautics.neoforge.events;

import com.simibubi.create.infrastructure.config.AllConfigs;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.events.AeronauticsClientEvents;
import dev.eriksonn.aeronautics.neoforge.index.AeroFluidsNeoForge;
import dev.eriksonn.aeronautics.util.AeroColors;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Vector3f;
import org.joml.Vector4f;

@EventBusSubscriber(modid = Aeronautics.MOD_ID, value = Dist.CLIENT)
public class AeroNeoForgeClientEvents {

    @SubscribeEvent
    public static void preClientTick(final ClientTickEvent.Pre event) {
        AeronauticsClientEvents.clientLevelTick(false);
    }

    @SubscribeEvent
    public static void postClientTick(final ClientTickEvent.Post event) {
        AeronauticsClientEvents.clientLevelTick(true);
    }

    @EventBusSubscriber(modid = Aeronautics.MOD_ID, value = Dist.CLIENT)
    public static class ModBusEvents {

        @SubscribeEvent
        public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {
            final Vector3f fogColor = new Color(AeroColors.LEVIBLEND_THE_FOG_IS_COMING, false).asVectorF();
            event.registerFluid(new IClientFluidExtensions() {
                @Override
                public void modifyFogColor(final Camera camera, final float partialTick, final ClientLevel level,
                                           final int renderDistance, final float darkenWorldAmount, final Vector4f fluidFogColor) {
                    fluidFogColor.set(fogColor.x(), fogColor.y(), fogColor.z(), fluidFogColor.w());
                }

                @Override
                public void modifyFogRender(final Camera camera, final FogEnvironment environment,
                                            final float renderDistance, final float partialTick, final FogData fogData) {
                    final float modifier = 1.0f / 32.0f * AllConfigs.client().chocolateTransparencyMultiplier.getF();
                    if (modifier != 1.0f) {
                        fogData.environmentalStart = -8.0f;
                        fogData.environmentalEnd = 96.0f * modifier;
                    }
                }
            }, AeroFluidsNeoForge.LEVITITE_BLEND.get());
        }
    }
}
