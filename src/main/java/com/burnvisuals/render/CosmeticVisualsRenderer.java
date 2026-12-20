package com.burnvisuals.render;

import java.util.ArrayDeque;
import java.util.Iterator;

import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.module.visuals.ChinaHatModule;
import com.burnvisuals.module.visuals.PlayerTrailModule;
import com.burnvisuals.module.visuals.WingsModule;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;

/** Renders local-player cosmetics with normal world depth testing. */
public final class CosmeticVisualsRenderer {
    private record Point(double x, double y, double z, long time) { }
    private static final ArrayDeque<Point> TRAIL = new ArrayDeque<>();
    private static long lastSample;
    private CosmeticVisualsRenderer() { }

    public static void initialize() {
        WorldRenderEvents.AFTER_ENTITIES.register(CosmeticVisualsRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || context.matrices() == null || context.consumers() == null) {
            TRAIL.clear();
            return;
        }

        var player = client.player;
        long now = System.nanoTime();
        PlayerTrailModule trail = ModuleManager.get().get("player_trail") instanceof PlayerTrailModule m && m.enabled() ? m : null;
        WingsModule wings = ModuleManager.get().get("wings") instanceof WingsModule m && m.enabled() ? m : null;
        ChinaHatModule hat = ModuleManager.get().get("china_hat") instanceof ChinaHatModule m && m.enabled() ? m : null;

        if (trail == null) {
            TRAIL.clear();
        } else if (now - lastSample >= 45_000_000L) {
            TRAIL.addLast(new Point(player.getX(), player.getY() + 0.08, player.getZ(), now));
            lastSample = now;
            while (TRAIL.size() > 180) TRAIL.removeFirst();
        }

        var camera = client.gameRenderer.getMainCamera().position();
        Render3D.begin(context.matrices(), context.consumers(), camera.x, camera.y, camera.z);
        try {
            if (trail != null) renderTrail(trail, now);
            if (wings != null) renderWings(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getBbHeight(), wings);
            if (hat != null) {
                double baseY = player.getY() + player.getBbHeight() + 0.08;
                Render3D.cone(player.getX(), baseY, player.getZ(), hat.radius(), hat.height(), 32,
                        hat.color(), Render3D.fade(hat.color(), 0.72f));
            }
        } finally {
            Render3D.end();
        }
    }

    private static void renderTrail(PlayerTrailModule module, long now) {
        long maxAge = (long) (module.lengthSeconds() * 1_000_000_000L);
        while (!TRAIL.isEmpty() && now - TRAIL.peekFirst().time() > maxAge) TRAIL.removeFirst();
        if (TRAIL.size() < 2) return;
        Iterator<Point> iterator = TRAIL.iterator();
        Point previous = iterator.next();
        while (iterator.hasNext()) {
            Point next = iterator.next();
            float a0 = 1.0f - Math.min(1.0f, (now - previous.time()) / (float) maxAge);
            float a1 = 1.0f - Math.min(1.0f, (now - next.time()) / (float) maxAge);
            Render3D.ribbon(previous.x(), previous.y(), previous.z(), next.x(), next.y(), next.z(),
                    module.width(), Render3D.fade(module.color(), a0), Render3D.fade(module.color(), a1));
            previous = next;
        }
    }

    private static void renderWings(double x, double y, double z, float yaw, double playerHeight, WingsModule module) {
        double angle = Math.toRadians(yaw);
        double sideX = Math.cos(angle);
        double sideZ = Math.sin(angle);
        double backX = Math.sin(angle);
        double backZ = -Math.cos(angle);
        double scale = module.size();
        double shoulderY = y + playerHeight * 0.68;
        for (int side : new int[]{-1, 1}) {
            double sx = x + sideX * side * 0.18 + backX * 0.10;
            double sz = z + sideZ * side * 0.18 + backZ * 0.10;
            double ex = x + sideX * side * 0.92 * scale + backX * 0.18;
            double ez = z + sideZ * side * 0.92 * scale + backZ * 0.18;
            double tipY = shoulderY + 0.46 * scale;
            Render3D.ribbon(sx, shoulderY, sz, ex, tipY, ez, 0.075 * scale, module.color(),
                    Render3D.fade(module.color(), 0.8f));
            for (int feather = 1; feather <= 4; feather++) {
                double t = feather / 5.0;
                double fx = sx + (ex - sx) * t;
                double fz = sz + (ez - sz) * t;
                double fy = shoulderY + (tipY - shoulderY) * t;
                double featherX = fx + sideX * side * 0.16 * scale;
                double featherZ = fz + sideZ * side * 0.16 * scale;
                Render3D.ribbon(fx, fy, fz, featherX, fy - 0.11 * scale, featherZ,
                        0.035 * scale, module.color(), Render3D.fade(module.color(), 0.55f));
            }
        }
    }
}