package dev.simulated_team.simulated.content.end_sea;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.simulated_team.simulated.content.blocks.void_anchor.VoidAnchorBlockEntity;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Camera;
import org.joml.Vector3d;
import org.joml.Vector3dc;

/**
 * End-sea shadow map renderer.
 * Veil AdvancedFbo / PostPipeline shadow map disabled for MC 26.4.1 Milestone 1;
 * to be ported to Blaze3D RenderTarget / RenderPipeline in Phase 3 polish.
 */
public class EndSeaShadowRenderer {
    public static final float SHADOW_VOLUME_RADIUS = 256f / 2f;
    private static final Vector3d SHADOW_CAMERA_POSITION = new Vector3d();
    private static final ObjectArrayList<Vector3dc> voidAnchors = new ObjectArrayList<>();

    public static boolean isEnabled() {
        return false;
    }

    public static void renderVoidAnchors(final Camera camera) {
        voidAnchors.clear();
    }

    public static boolean renderingShadowMap() {
        return false;
    }

    public static Vector3dc getLastRenderOrigin() {
        return SHADOW_CAMERA_POSITION;
    }

    public static void addVoidAnchor(final VoidAnchorBlockEntity voidAnchor) {
        voidAnchors.add(Sable.HELPER.projectOutOfSubLevel(voidAnchor.getLevel(), JOMLConversion.atCenterOf(voidAnchor.getBlockPos())));
    }
}
