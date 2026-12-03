package com.vishal.webscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class WebScreenRaycast {
    public static volatile BlockPos lastPos = null;
    public static volatile Direction lastFacing = Direction.NORTH;
    public static volatile float lastW = 3.0f;
    public static volatile float lastH = 2.0f;

    public static float[] raycast(MinecraftClient client) {
        if (lastPos == null || client.player == null) return null;

        Vec3d eye = client.player.getCameraPosVec(1.0f);
        Vec3d dir = client.player.getRotationVec(1.0f);

        Vec3d normal = Vec3d.of(lastFacing.getVector());
        double denom = dir.dotProduct(normal);
        if (Math.abs(denom) < 1e-5) return null;

        Vec3d center = new Vec3d(lastPos.getX() + 0.5, lastPos.getY() + 0.5, lastPos.getZ() + 0.5)
                .add(normal.multiply(0.505));

        double t = center.subtract(eye).dotProduct(normal) / denom;
        if (t < 0.2 || t > 10.0) return null;

        Vec3d hit = eye.add(dir.multiply(t));
        Vec3d rel = hit.subtract(center);

        // Local right vector when looking at the front face
        Vec3d right = switch (lastFacing) {
            case SOUTH -> new Vec3d(1, 0, 0);
            case NORTH -> new Vec3d(-1, 0, 0);
            case EAST  -> new Vec3d(0, 0, -1);
            case WEST  -> new Vec3d(0, 0, 1);
            default    -> new Vec3d(1, 0, 0);
        };

        double localX = rel.dotProduct(right);
        double localY = rel.y; // bottom of screen is -0.5, top is -0.5 + lastH

        float u = (float) ((localX + (lastW / 2.0)) / lastW);
        float v = (float) (1.0 - ((localY + 0.5) / lastH));

        if (u >= 0f && u <= 1f && v >= 0f && v <= 1f) {
            return new float[]{u, v};
        }
        return null;
    }
}
