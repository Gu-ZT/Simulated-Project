package dev.eriksonn.aeronautics.neoforge.index;

import dev.anvilcraft.lib.v2.registrum.util.entry.FluidEntry;
import dev.eriksonn.aeronautics.Aeronautics;
import dev.eriksonn.aeronautics.index.AeroSoundEvents;
import dev.eriksonn.aeronautics.neoforge.content.fluids.levitite.LevititeBlendNeoForge;
import dev.simulated_team.simulated.registrate.SimulatedRegistrate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;

public class AeroFluidsNeoForge {
    public static final SimulatedRegistrate REGISTRATE = Aeronautics.getRegistrate();

    public static final FluidEntry<LevititeBlendNeoForge> LEVITITE_BLEND = REGISTRATE
            .fluid("levitite_blend", LevititeBlendNeoForge::new)
            .fluidModel(Aeronautics.path("block/levitite_blend_still"), Aeronautics.path("block/levitite_blend_flow"))
            .lang("Levitite Blend")
            .properties(p -> p
                    .explosionResistance(100f)
                    .drag(0.5f)
                    .fogType(FogType.WATER)
                    .useCameraPositionForFogDetection()
                    .soundEvent(AeroSoundEvents.LEVITITE_BLEND_FILL.event())
                    .sound(SoundActions.BUCKET_EMPTY, AeroSoundEvents.LEVITITE_BLEND_EMPTY.event()))
            .block()
            .build()
            .bucket()
            .build()
            .register();

    public static void registerFluidInteractions() {
        final FluidInteractionRegistry.InteractionInformation interaction = new FluidInteractionRegistry.InteractionInformation(
                LEVITITE_BLEND.get(),
                fluidState -> fluidState.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.CALCITE.defaultBlockState()
        );

        FluidInteractionRegistry.addInteraction(Fluids.LAVA, interaction);
    }

    public static void init() {
    }
}
