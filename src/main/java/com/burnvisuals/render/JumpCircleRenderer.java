package com.burnvisuals.render;

import java.util.ArrayDeque;
import java.util.Iterator;

import com.burnvisuals.core.theme.ColorUtils;
import com.burnvisuals.module.ModuleManager;
import com.burnvisuals.module.visuals.JumpCirclesModule;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;

/** Depth-tested, local-only jump rings. No entities or blocks are revealed through walls. */
public final class JumpCircleRenderer {
    private record Circle(double x, double y, double z, long createdAt) { }
    private static final ArrayDeque<Circle> ACTIVE = new ArrayDeque<>();
    private static boolean wasOnGround = true;

    private JumpCircleRenderer() { }

    public static void initialize() {
        WorldRenderEvents.AFTER_ENTITIES.register(JumpCircleRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) {
            ACTIVE.clear();
            wasOnGround = true;
            return;
        }
        if (!(ModuleManager.get().get("jump_circles") instanceof JumpCirclesModule module) || !module.enabled()) {
            ACTIVE.clear();
            wasOnGround = client.player.onGround();
            return;
        }

        boolean onGround = client.player.onGround();
        if (wasOnGround && !onGround && ACTIVE.size() < 12) {
            ACTIVE.addLast(new Circle(client.player.getX(), client.player.getY() + 0.04,
                    client.player.getZ(), System.nanoTime()));
        }
        wasOnGround = onGround;

        if (context.matrices() == null || context.consumers() == null) return;
        var camera = client.gameRenderer.getMainCamera().getPosition();
        Render3D.begin(context.matrices(), context.consumers(), camera.x, camera.y, camera.z);
        try {
            long now = System.nanoTime();
            Iterator<Circle> iterator = ACTIVE.iterator();
            while (iterator.hasNext()) {
                Circle circle = iterator.next();
                float progress = (now - circle.createdAt()) / (module.durationMs() * 1_000_000.0f);
                if (progress >= 1.0f) {
                    iterator.remove();
                    continue;
                }
                float eased = 1.0f - (1.0f - progress) * (1.0f - progress);
                float radius = module.radius() * (0.35f + eased * 0.65f);
                int alpha = Math.round((1.0f - progress) * 210);
                int color = ColorUtils.withAlpha(module.color(), alpha);
                int edge = ColorUtils.withAlpha(module.color(), Math.max(0, alpha - 110));
                Render3D.ringGradient(circle.x(), circle.y(), circle.z(), radius,
                        0.055f * (1.0f - progress * 0.35f), 48, color, edge);
            }
        } finally {
            Render3D.end();
        }
    }
}
