package dev.simulated_team.simulated.util;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.anvilcraft.lib.v2.rendering.gui.GuiRenderExtras;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.BoundingBox3d;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Collection;

/**
 * Sub-level 3D Picture-in-Picture renderer for Contraption Diagrams.
 * Uses AnvilLib's Vulkan/OpenGL-safe {@link GuiRenderExtras#submitStructure} pipeline.
 */
public class SimpleSubLevelGroupRenderer {
    public static boolean RENDERING_SIMPLE = false;
    private static final int MAX_SCAN_AXIS = 48;

    /**
     * @return the chain of sub-levels that should render with a given sub-level into a diagram
     */
    public static Collection<ClientSubLevel> getRenderedChain(final ClientSubLevel subLevel) {
        final ObjectOpenHashSet<ClientSubLevel> visited = new ObjectOpenHashSet<>();
        final ObjectOpenHashSet<ClientSubLevel> frontier = new ObjectOpenHashSet<>();

        frontier.add(subLevel);

        while (!frontier.isEmpty()) {
            final ClientSubLevel current = frontier.iterator().next();

            frontier.remove(current);
            visited.add(current);

            final Iterable<SubLevel> intersecting = Sable.HELPER.getAllIntersecting(current.getLevel(), new BoundingBox3d(current.boundingBox()));

            for (final SubLevel neighbor : intersecting) {
                final ClientSubLevel serverNeighbor = (ClientSubLevel) neighbor;

                if (!visited.contains(serverNeighbor)) {
                    frontier.add(serverNeighbor);
                }
            }
        }

        return visited;
    }

    /**
     * Computes tight non-air plot bounds for the given sub-level, clamped to {@link #MAX_SCAN_AXIS} per axis.
     *
     * @return a 2-element array {@code [minPos, maxPos]}, or {@code null} if no non-air blocks exist
     */
    public static @Nullable BlockPos[] findTightBounds(final SubLevel subLevel) {
        if (subLevel == null || subLevel.isRemoved()) {
            return null;
        }
        final Level level = subLevel.getLevel();
        if (level == null) {
            return null;
        }
        final BoundingBox3ic plotBounds = subLevel.getPlot().getBoundingBox();
        final int cx = (plotBounds.minX() + plotBounds.maxX()) / 2;
        final int cy = (plotBounds.minY() + plotBounds.maxY()) / 2;
        final int cz = (plotBounds.minZ() + plotBounds.maxZ()) / 2;
        final int half = MAX_SCAN_AXIS / 2;

        final int startX = Math.max(plotBounds.minX(), cx - half);
        final int endX = Math.min(plotBounds.maxX(), cx + half);
        final int startY = Math.max(plotBounds.minY(), cy - half);
        final int endY = Math.min(plotBounds.maxY(), cy + half);
        final int startZ = Math.max(plotBounds.minZ(), cz - half);
        final int endZ = Math.min(plotBounds.maxZ(), cz + half);

        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;

        final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = startY; y <= endY; y++) {
            for (int z = startZ; z <= endZ; z++) {
                for (int x = startX; x <= endX; x++) {
                    cursor.set(x, y, z);
                    if (!level.getBlockState(cursor).isAir()) {
                        if (x < minX) minX = x;
                        if (y < minY) minY = y;
                        if (z < minZ) minZ = z;
                        if (x > maxX) maxX = x;
                        if (y > maxY) maxY = y;
                        if (z > maxZ) maxZ = z;
                    }
                }
            }
        }

        if (minX > maxX) {
            return null;
        }
        return new BlockPos[]{new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ)};
    }

    /**
     * Submits a Vulkan/OpenGL-safe 3D Picture-in-Picture render of {@code subLevel} into screen rectangle
     * {@code [x0, y0, x1, y1]}, aligned to the diagram orthographic projection centered at {@code focusCenter}
     * with camera orientation {@code orientation} and orthographic half-height {@code radius}.
     */
    public static void submitPip(
            final GuiGraphicsExtractor graphics,
            final SubLevel subLevel,
            final BlockPos minPos,
            final BlockPos maxPos,
            final int x0,
            final int y0,
            final int x1,
            final int y1,
            final Vector3dc focusCenter,
            final Quaternionfc orientation,
            final float radius
    ) {
        if (subLevel == null || subLevel.isRemoved() || minPos == null || maxPos == null) {
            return;
        }
        if (x1 <= x0 || y1 <= y0 || radius <= 0.0f) {
            return;
        }
        final Level rawLevel = subLevel.getLevel();
        if (!(rawLevel instanceof final BlockAndTintGetter tintLevel)) {
            return;
        }

        final float pipScale = (y1 - y0) / (2.0f * radius);
        final PoseStack pose3D = new PoseStack();
        pose3D.rotate(new Quaternionf(orientation).conjugate());
        pose3D.translate(
                -(float) (focusCenter.x() - 0.5),
                -(float) (focusCenter.y() - 0.5),
                -(float) (focusCenter.z() - 0.5)
        );

        final Matrix3x2fStack guiPose = graphics.pose();
        guiPose.pushMatrix();
        guiPose.identity();
        GuiRenderExtras.submitStructure(
                graphics,
                new FullBrightLevelView(tintLevel),
                minPos,
                maxPos,
                x0,
                y0,
                x1,
                y1,
                pipScale,
                false,
                false,
                pose3D
        );
        guiPose.popMatrix();
    }

    public static void renderChain(final SubLevel subLevel, final Matrix4f modelView, final Matrix4f projectionMat, final Vector3d cameraPosition, final Quaternionf orientation, final float partialTicks) {
        // Rendered via submitPip() during DiagramScreen / DiagramStickyNote GUI extraction
    }

    public static void renderGroup(final ClientLevel level, final Collection<ClientSubLevel> subLevels, final Matrix4f modelView, final Matrix4f projectionMat, final Vector3d cameraPosition, final Quaternionf orientation, final float partialTicks, final boolean renderPlayers) {
        // Rendered via submitPip() during DiagramScreen / DiagramStickyNote GUI extraction
    }

    /**
     * Full-bright {@link BlockAndTintGetter} delegate so contraption diagrams stay cleanly illuminated
     * regardless of world time of day or underground light levels.
     */
    private static final class FullBrightLevelView implements BlockAndTintGetter {
        private final BlockAndTintGetter delegate;

        private FullBrightLevelView(final BlockAndTintGetter delegate) {
            this.delegate = delegate;
        }

        @Override
        public CardinalLighting cardinalLighting() {
            return this.delegate.cardinalLighting();
        }

        @Override
        public int getBlockTint(final BlockPos pos, final ColorResolver colorResolver) {
            return this.delegate.getBlockTint(pos, colorResolver);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return this.delegate.getLightEngine();
        }

        @Override
        public int getBrightness(final LightLayer layer, final BlockPos pos) {
            return 15;
        }

        @Override
        public int getRawBrightness(final BlockPos pos, final int amount) {
            return 15;
        }

        @Override
        public boolean canSeeSky(final BlockPos pos) {
            return true;
        }

        @Override
        public @Nullable BlockEntity getBlockEntity(final BlockPos pos) {
            return this.delegate.getBlockEntity(pos);
        }

        @Override
        public BlockState getBlockState(final BlockPos pos) {
            return this.delegate.getBlockState(pos);
        }

        @Override
        public FluidState getFluidState(final BlockPos pos) {
            return this.delegate.getFluidState(pos);
        }

        @Override
        public int getHeight() {
            return this.delegate.getHeight();
        }

        @Override
        public int getMinY() {
            return this.delegate.getMinY();
        }
    }
}
