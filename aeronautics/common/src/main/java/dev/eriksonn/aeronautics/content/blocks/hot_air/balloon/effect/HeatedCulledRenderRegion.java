package dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.effect;

import dev.eriksonn.aeronautics.content.blocks.hot_air.balloon.Balloon;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.render.region.SimpleCulledRenderRegionBuilder;
import dev.ryanhcode.sable.util.LevelAccelerator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.system.NativeResource;

/**
 * Balloon heated air volume mesh region.
 * VertexBuffer/ShaderInstance rendering disabled for MC 26.4.1 Milestone 1;
 * to be ported to Blaze3D GpuBuffer/RenderPipeline in Phase 3 polish.
 */
public class HeatedCulledRenderRegion implements NativeResource {
    private Vec3 origin = Vec3.ZERO;
    private final LevelAccelerator accelerator;

    public HeatedCulledRenderRegion(final LevelAccelerator accelerator, final Balloon balloon) {
        this.accelerator = accelerator;
        final BoundingBox3ic bounds = balloon.getBounds();
        this.origin = Vec3.atLowerCornerOf(new BlockPos(bounds.minX(), bounds.minY(), bounds.minZ()));
    }

    public void render(final Matrix4f modelView, final Matrix4f projectionMatrix) {
        // Milestone 1 no-op until ported to MC 26.4.1 RenderPipeline
    }

    public void build() {
        // Milestone 1 no-op until ported to MC 26.4.1 RenderPipeline
    }

    public Vec3 getOrigin() {
        return this.origin;
    }

    public SimpleCulledRenderRegionBuilder createMeshBuilder(final int gridSize) {
        return new HeatedCulledRenderRegionBuilder(BlockPos.containing(this.getOrigin()), this.accelerator, gridSize);
    }

    @Override
    public void free() {
        // Milestone 1 no-op
    }
}
