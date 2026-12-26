package dev.simulated_team.simulated.neoforge.service;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.content.blocks.auger_shaft.AugerShaftBlock;
import dev.simulated_team.simulated.content.blocks.util.AbstractDirectionalAxisBlock;
import dev.simulated_team.simulated.data.SimBlockStateGen;
import dev.simulated_team.simulated.data.neoforge.AugerShaftGen;
import dev.simulated_team.simulated.service.SimBlockStateService;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Function;

public class NeoForgeSimBlockStateService implements SimBlockStateService {

    @Override
    public <T extends Block> void genericModelBuilder(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov, final Function<BlockState, SimBlockStateGen.XYHolder> xyGetter, final Function<BlockState, Object> modelGetter) {
        // Pre-generated blockstate JSONs exist in src/generated/resources
    }

    @Override
    public <P extends AugerShaftBlock> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, P>, RegistrumBlockModelGenerator>> augerShaftGenerate(final String name, final boolean cog) {
        return AugerShaftGen.generate(name, cog);
    }

    @Override
    public <T extends AbstractDirectionalAxisBlock> void directionalAxisBlock(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov,
                                                                              final BiFunction<BlockState, Boolean, Object> modelFunc) {
        // Pre-generated blockstate JSONs exist in src/generated/resources
    }

}
