package com.vishal.webscreen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WebScreenRaycast {
    public static class ScreenBounds {
        public final String id;
        public final BlockPos pos;
        public final Direction facing;
        public final float w, h;
        public final long lastSeen;

        public ScreenBounds(String id, BlockPos pos, Direction facing, float w, float h, long lastSeen) {
            this.id = id; this.pos = pos; this.facing = facing;
            this.w = w; this.h = h; this.lastSeen = lastSeen;
        }
    }

    public static class HitResult {
        public final String screenId;
        public final float u, v;
        public HitResult(String screenId, float u, float v) {
            this.screenId = screenId; this.u = u; this.v = v;
        }
    }

    private static final Map<String, ScreenBounds> SCREENS = new ConcurrentHashMap<>();

    public static void updateScreen(String id, BlockPos pos, Direction facing, float w, float h) {
        SCREENS.put(id, new ScreenBounds(id, pos, facing, w, h, System.currentTimeMillis()));
    }

    public static HitResult raycast(MinecraftClient client) {
        if (client.player == null) return null;
        long now = System.currentTimeMillis();
        Vec3d eye = client.player.getCameraPosVec(1.0f);
        Vec3d dir = client.player.getRotationVec(1.0f);

        HitResult best = null;
        double bestT = Double.MAX_VALUE;

        for (ScreenBounds s : SCREENS.values()) {
            if (now - s.lastSeen > 2500L) continue;
            Vec3d normal = Vec3d.of(s.facing.getVector());
            double denom = dir.dotProduct(normal);
            if (Math.abs(denom) < 1e-5) continue;

            Vec3d center = new Vec3d(s.pos.getX() + 0.5, s.pos.getY() + 0.5, s.pos.getZ() + 0.5)
                    .add(normal.multiply(0.505));
            double t = center.subtract(eye).dotProduct(normal) / denom;
            if (t < 0.2 || t > 10.0 || t >= bestT) continue;

            Vec3d hit = eye.add(dir.multiply(t));
            Vec3d rel = hit.subtract(center);
            Vec3d right = switch (s.facing) {
                case SOUTH -> new Vec3d(1, 0, 0);
                case NORTH -> new Vec3d(-1, 0, 0);
                case EAST  -> new Vec3d(0, 0, -1);
                case WEST  -> new Vec3d(0, 0, 1);
                default    -> new Vec3d(1, 0, 0);
            };
            double localX = rel.dotProduct(right);
            double localY = rel.y;
            float u = (float) ((localX + (s.w / 2.0)) / s.w);
            float v = (float) (1.0 - ((localY + 0.5) / s.h));
            if (u >= 0f && u <= 1f && v >= 0f && v <= 1f) {
                bestT = t;
                best = new HitResult(s.id, u, v);
            }
        }
        return best;
    }
}
