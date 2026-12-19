package dev.culler;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

/**
 * Keeps vanilla nametag rendering unchanged for every player whose nametag
 * can intersect the camera view. Only labels far outside the viewport are
 * skipped; there is no artificial player-count or distance limit.
 */
public class NametagCuller implements ClientModInitializer {

    private static final double VIEWPORT_MARGIN = 1.35;

    @Override
    public void onInitializeClient() {
        // The mixin performs a cheap viewport test when vanilla asks whether
        // a player name label should be rendered.
    }

    public static boolean isOutsideView(AbstractClientPlayerEntity player) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null || client.player == null) {
            return false;
        }

        Camera camera = client.gameRenderer.getCamera();
        if (camera == null || !camera.isReady()) {
            return false;
        }

        Vec3d cameraPos = camera.getCameraPos();
        Camera.Projection projection = camera.getProjection();

        Vec3d topLeft = projection.getTopLeft();
        Vec3d topRight = projection.getTopRight();
        Vec3d bottomLeft = projection.getBottomLeft();
        Vec3d bottomRight = projection.getBottomRight();

        Vec3d center = topLeft.add(topRight).add(bottomLeft).add(bottomRight).multiply(0.25);
        Vec3d forward = center.subtract(cameraPos).normalize();
        double planeDepth = center.subtract(cameraPos).dotProduct(forward);
        if (planeDepth <= 1.0E-6) {
            return false;
        }

        Vec3d right = topRight.subtract(topLeft).normalize();
        Vec3d up = topLeft.subtract(bottomLeft).normalize();

        double halfWidth = topRight.subtract(topLeft).length() * 0.5 / planeDepth;
        double halfHeight = topLeft.subtract(bottomLeft).length() * 0.5 / planeDepth;

        // Vanilla places the player label above the entity's bounding box.
        Vec3d labelPos = new Vec3d(
            player.getX(),
            player.getY() + player.getHeight() + 0.5,
            player.getZ()
        );

        Vec3d relative = labelPos.subtract(cameraPos);
        double depth = relative.dotProduct(forward);
        if (depth <= 1.0E-6) {
            return true;
        }

        double screenX = Math.abs(relative.dotProduct(right)) / depth;
        double screenY = Math.abs(relative.dotProduct(up)) / depth;

        // The generous margin prevents labels near screen edges from popping
        // out while their text still overlaps the visible viewport.
        return screenX > halfWidth * VIEWPORT_MARGIN
            || screenY > halfHeight * VIEWPORT_MARGIN;
    }
}
