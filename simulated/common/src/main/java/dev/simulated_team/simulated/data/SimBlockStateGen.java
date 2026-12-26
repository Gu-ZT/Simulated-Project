package dev.simulated_team.simulated.data;

import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;
import dev.anvilcraft.lib.v2.registrum.builders.ItemBuilder;
import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import dev.anvilcraft.lib.v2.util.nullness.NonNullBiConsumer;
import dev.anvilcraft.lib.v2.util.nullness.NonNullFunction;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import dev.simulated_team.simulated.content.blocks.symmetric_sail.SymmetricSailBlock;
import dev.simulated_team.simulated.content.blocks.util.AbstractDirectionalAxisBlock;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class SimBlockStateGen {

    public static <T extends Block> NonNullSupplier<NonNullBiConsumer<DataGenContext<Block, T>, RegistrumBlockModelGenerator>> noopBlockstate() {
        return () -> (c, p) -> {};
    }

    public static <T extends DirectionalAxisKineticBlock> void directionalKineticAxisBlockstate(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov) {
    }

    public static <T extends Block> void facingPoweredAxisBlockstate(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov) {
    }

    public static <T extends Block> void facingBlockstate(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov, final String modelPath) {
    }

    public static <T extends Block> void horizontalFacingLitBlockstate(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov) {
    }

    public static <T extends Block> void redstoneInductorBlockstate(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov) {
    }

    public static <T extends DirectionalAxisKineticBlock> void directionalPoweredAxisBlockstate(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov) {
    }

    public static <I extends BlockItem> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, I>, RegistrumItemModelGenerator>> coloredBlockItemModel(final String texture, final String... folders) {
        return () -> (c, p) -> {};
    }

    public static <T extends AbstractDirectionalAxisBlock> void directionalAxisBlock(final DataGenContext<Block, T> ctx, final RegistrumBlockModelGenerator prov) {
    }

    public static XYHolder xySymmetricSail(final BlockState state) {
        final Direction.Axis axis = state.getValue(SymmetricSailBlock.AXIS);
        return new XYHolder(axis == Direction.Axis.Y ? 0 : 90, axis == Direction.Axis.X ? 90 : axis == Direction.Axis.Z ? 180 : 0);
    }

    public static XYHolder xyAltitudeSensor(final BlockState state) {
        final int yRot = ((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180) % 360;
        final int xRot = state.getValue(BlockStateProperties.ATTACH_FACE).ordinal() * 90;

        return new XYHolder(xRot, yRot);
    }

    public static <I extends BlockItem, P> NonNullFunction<ItemBuilder<I, P>, P> customItemModel(final Identifier path) {
        return b -> b.model(SimBlockStateGen.customBlockItemModel(path))
                .build();
    }

    public static <I extends BlockItem> NonNullSupplier<NonNullBiConsumer<DataGenContext<Item, I>, RegistrumItemModelGenerator>> customBlockItemModel(
            final Identifier path) {
        return () -> (c, p) -> {};
    }

    public static XYHolder xyLaser(final BlockState state) {
        final Direction dir = state.getValue(BlockStateProperties.HORIZONTAL_FACING);

        final int yRot = (int) ((dir.getAxis().isVertical() ? 0 : dir.toYRot()) + 180);
        final int xRot = switch (state.getValue(DirectedDirectionalBlock.TARGET)) {
            case CEILING -> -90;
            case WALL -> 0;
            case FLOOR -> 90;
        };

        return new SimBlockStateGen.XYHolder((xRot + 360) % 360, (yRot + 360) % 360);
    }

    public record XYHolder(int xRot, int yRot) {
    }

}
