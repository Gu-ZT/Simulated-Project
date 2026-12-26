package dev.simulated_team.simulated.service;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.content.blocks.auger_shaft.AugerShaftBlock;
import dev.simulated_team.simulated.content.blocks.util.AbstractDirectionalAxisBlock;
import dev.simulated_team.simulated.data.SimBlockStateGen;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;
import java.util.function.Function;

public interface SimBlockStateService {

	SimBlockStateService INSTANCE = ServiceUtil.load(SimBlockStateService.class);

	<T extends Block> void genericModelBuilder(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov, final Function<BlockState, SimBlockStateGen.XYHolder> xyGetter, final Function<BlockState, Object> modelGetter);

	<P extends AugerShaftBlock> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, P>, RegistrumBlockModelGenerator>> augerShaftGenerate(String name, boolean cog);

	<T extends AbstractDirectionalAxisBlock> void directionalAxisBlock(DataGenContext<Block, T> ctx, RegistrumBlockModelGenerator prov, BiFunction<BlockState, Boolean, Object> modelFunc);
}
