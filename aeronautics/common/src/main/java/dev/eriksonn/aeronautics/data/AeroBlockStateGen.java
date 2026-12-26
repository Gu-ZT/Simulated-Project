package dev.eriksonn.aeronautics.data;

import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Optional;

public class AeroBlockStateGen {
	private static final TextureSlot SLOT_ZERO = TextureSlot.create("0");

	public static <T extends DirectionalAxisKineticBlock> void directionalPoweredAxisBlockstate(
			final DataGenContext<Block, T> ctx,
			final RegistrumBlockModelGenerator prov) {
		prov.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(ctx.get())
						.with(PropertyDispatch.initial(
								DirectionalAxisKineticBlock.FACING,
								DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE,
								BlockStateProperties.POWERED
						).generate((facing, alongFirst, powered) -> {
							final boolean vertical = facing.getAxis().isVertical() || !alongFirst;
							final Identifier model = prov.modLoc("block/" + ctx.getName() + "/block_"
									+ (vertical ? "vertical" : "horizontal")
									+ (powered ? "_powered" : ""));
							final VariantMutator rot = switch (facing) {
								case DOWN -> BlockModelGenerators.X_ROT_180;
								case UP -> BlockModelGenerators.NOP;
								case NORTH -> BlockModelGenerators.X_ROT_90;
								case SOUTH -> BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_180);
								case WEST -> BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_270);
								case EAST -> BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_90);
							};
							return BlockModelGenerators.plainVariant(model).with(rot);
						}))
		);
	}

	public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> facingBlockstate(final String modelPath) {
		return () -> (ctx, prov) -> prov.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(ctx.get(), BlockModelGenerators.plainVariant(prov.modLoc(modelPath)))
						.with(BlockModelGenerators.ROTATION_FACING)
		);
	}

	public static <T extends Block> void axisBlock(
			final DataGenContext<Block, T> ctx,
			final RegistrumBlockModelGenerator prov,
			final Identifier modelId) {
		prov.blockStateOutput.accept(
				MultiVariantGenerator.dispatch(ctx.get(), BlockModelGenerators.plainVariant(modelId))
						.with(PropertyDispatch.modify(RotatedPillarKineticBlock.AXIS)
								.select(Direction.Axis.Y, BlockModelGenerators.NOP)
								.select(Direction.Axis.Z, BlockModelGenerators.X_ROT_90)
								.select(Direction.Axis.X, BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_90)))
		);
	}

	public static <I extends BlockItem> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, I>, RegistrumItemModelGenerator>> coloredBlockItemModel(
			final String texture,
			final String... folders) {
		return () -> (c, p) -> {
			StringBuilder path = new StringBuilder("block");
			for (final String folder : folders) {
				path.append("/").append("_".equals(folder) ? c.getName() : folder);
			}
			final ModelTemplate template = new ModelTemplate(Optional.of(p.modLoc(path.toString())), Optional.empty(), SLOT_ZERO);
			final TextureMapping textures = new TextureMapping().put(SLOT_ZERO, new Material(p.modLoc("block/" + texture)));
			final Identifier modelId = template.create(p.modLoc("item/" + c.getName()), textures, p.modelOutput);
			p.createWithExistingModel(c.get(), modelId);
		};
	}
}
