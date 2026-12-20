package com.burnvisuals.render;

import org.joml.Matrix4f;
import org.joml.Vector4f;

import com.burnvisuals.core.event.events.Render3DEvent;
import com.burnvisuals.core.theme.ColorUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * 3D drawing toolkit and world-to-screen projection.
 *
 * <p>Everything is rendered with the normal depth test, so nothing is ever
 * visible through opaque blocks (anti-cheat safe: no ESP/wallhack).
 *
 * <p>Usage inside a {@code Render3DEvent} listener:
 * <pre>
 *   Render3D.begin(event);
 *   Render3D.ring(x, y, z, 1.2f, 0.08f, 32, color);
 *   Render3D.end();
 * </pre>
 * All world coordinates are absolute; the camera offset is applied internally.
 * No objects are allocated per call.
 */
public final class Render3D {
    private static PoseStack poseStack;
    private static MultiBufferSource buffers;
    private static double camX;
    private static double camY;
    private static double camZ;

    private static final Matrix4f VIEW_PROJECTION = new Matrix4f();
    private static final Vector4f SCRATCH = new Vector4f();
    private static boolean matricesValid;

    private Render3D() {
    }

    // =====================================================================
    // Frame setup
    // =====================================================================

    public static void begin(Render3DEvent event) {
        begin(event.poseStack(), event.buffers(), event.cameraX(), event.cameraY(), event.cameraZ());
    }

    public static void begin(PoseStack stack, MultiBufferSource source, double cameraX, double cameraY, double cameraZ) {
        poseStack = stack;
        buffers = source;
        camX = cameraX;
        camY = cameraY;
        camZ = cameraZ;
    }

    public static void end() {
        poseStack = null;
        buffers = null;
    }

    /**
     * Stores the camera matrices of the current frame (called from the world
     * render mixin). {@code view} must be rotation only (camera-relative
     * rendering) and {@code projection} the perspective matrix.
     */
    public static void captureMatrices(Matrix4f view, Matrix4f projection) {
        VIEW_PROJECTION.set(projection).mul(view);
        matricesValid = true;
    }

    public static void setCamera(double x, double y, double z) {
        camX = x;
        camY = y;
        camZ = z;
    }

    // =====================================================================
    // Projection
    // =====================================================================

    /**
     * Projects a world position to GUI-scaled screen coordinates.
     *
     * @param out receives {@code out[0]=x, out[1]=y, out[2]=depth (0..1)}; needs length 3
     * @return false when the point is behind the camera or no matrices were captured
     */
    public static boolean worldToScreen(double x, double y, double z, float[] out) {
        if (!matricesValid) {
            return false;
        }
        SCRATCH.set((float) (x - camX), (float) (y - camY), (float) (z - camZ), 1f);
        VIEW_PROJECTION.transform(SCRATCH);
        if (SCRATCH.w <= 0.001f) {
            return false;
        }
        float ndcX = SCRATCH.x / SCRATCH.w;
        float ndcY = SCRATCH.y / SCRATCH.w;
        float ndcZ = SCRATCH.z / SCRATCH.w;
        Minecraft mc = Minecraft.getInstance();
        out[0] = (ndcX * 0.5f + 0.5f) * mc.getWindow().getGuiScaledWidth();
        out[1] = (1f - (ndcY * 0.5f + 0.5f)) * mc.getWindow().getGuiScaledHeight();
        out[2] = ndcZ * 0.5f + 0.5f;
        return true;
    }

    /** Same as {@link #worldToScreen} but also reports whether the point is inside the visible screen. */
    public static boolean worldToScreenOnScreen(double x, double y, double z, float[] out) {
        if (!worldToScreen(x, y, z, out)) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return out[0] >= 0 && out[1] >= 0
                && out[0] <= mc.getWindow().getGuiScaledWidth()
                && out[1] <= mc.getWindow().getGuiScaledHeight();
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private static VertexConsumer quads() {
        return buffers.getBuffer(RenderTypes.debugQuads());
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, double x, double y, double z, int color) {
        consumer.addVertex(matrix, (float) (x - camX), (float) (y - camY), (float) (z - camZ)).setColor(color);
    }

    private static boolean ready() {
        return poseStack != null && buffers != null;
    }

    // =====================================================================
    // Primitives
    // =====================================================================

    /** Axis aligned translucent filled box between two corners. */
    public static void filledBox(double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        if (!ready()) {
            return;
        }
        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = quads();
        // bottom
        vertex(c, m, x1, y1, z1, color);
        vertex(c, m, x2, y1, z1, color);
        vertex(c, m, x2, y1, z2, color);
        vertex(c, m, x1, y1, z2, color);
        // top
        vertex(c, m, x1, y2, z1, color);
        vertex(c, m, x1, y2, z2, color);
        vertex(c, m, x2, y2, z2, color);
        vertex(c, m, x2, y2, z1, color);
        // north
        vertex(c, m, x1, y1, z1, color);
        vertex(c, m, x1, y2, z1, color);
        vertex(c, m, x2, y2, z1, color);
        vertex(c, m, x2, y1, z1, color);
        // south
        vertex(c, m, x1, y1, z2, color);
        vertex(c, m, x2, y1, z2, color);
        vertex(c, m, x2, y2, z2, color);
        vertex(c, m, x1, y2, z2, color);
        // west
        vertex(c, m, x1, y1, z1, color);
        vertex(c, m, x1, y1, z2, color);
        vertex(c, m, x1, y2, z2, color);
        vertex(c, m, x1, y2, z1, color);
        // east
        vertex(c, m, x2, y1, z1, color);
        vertex(c, m, x2, y2, z1, color);
        vertex(c, m, x2, y2, z2, color);
        vertex(c, m, x2, y1, z2, color);
    }

    /** Wireframe box drawn as 12 thin quads (edges), {@code thickness} in blocks. */
    public static void wireBox(double x1, double y1, double z1, double x2, double y2, double z2, double thickness, int color) {
        double t = thickness * 0.5;
        // 4 edges along X
        filledBox(x1, y1 - t, z1 - t, x2, y1 + t, z1 + t, color);
        filledBox(x1, y1 - t, z2 - t, x2, y1 + t, z2 + t, color);
        filledBox(x1, y2 - t, z1 - t, x2, y2 + t, z1 + t, color);
        filledBox(x1, y2 - t, z2 - t, x2, y2 + t, z2 + t, color);
        // 4 edges along Y
        filledBox(x1 - t, y1, z1 - t, x1 + t, y2, z1 + t, color);
        filledBox(x2 - t, y1, z1 - t, x2 + t, y2, z1 + t, color);
        filledBox(x1 - t, y1, z2 - t, x1 + t, y2, z2 + t, color);
        filledBox(x2 - t, y1, z2 - t, x2 + t, y2, z2 + t, color);
        // 4 edges along Z
        filledBox(x1 - t, y1 - t, z1, x1 + t, y1 + t, z2, color);
        filledBox(x2 - t, y1 - t, z1, x2 + t, y1 + t, z2, color);
        filledBox(x1 - t, y2 - t, z1, x1 + t, y2 + t, z2, color);
        filledBox(x2 - t, y2 - t, z1, x2 + t, y2 + t, z2, color);
    }

    /** Flat horizontal ring lying on the plane {@code y}; {@code width} is the ring thickness in blocks. */
    public static void ring(double cx, double y, double cz, double radius, double width, int segments, int color) {
        ringGradient(cx, y, cz, radius, width, segments, color, color);
    }

    /**
     * Flat ring whose outer edge uses {@code innerColor} fading towards
     * {@code outerColor} (alpha fade for jump circles).
     */
    public static void ringGradient(double cx, double y, double cz, double radius, double width, int segments,
                                    int innerColor, int outerColor) {
        if (!ready() || segments < 3) {
            return;
        }
        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = quads();
        double inner = Math.max(0.0, radius - width * 0.5);
        double outer = radius + width * 0.5;
        double step = Math.PI * 2.0 / segments;
        double cos0 = 1.0;
        double sin0 = 0.0;
        for (int i = 0; i < segments; i++) {
            double a1 = (i + 1) * step;
            double cos1 = Math.cos(a1);
            double sin1 = Math.sin(a1);
            vertex(c, m, cx + cos0 * inner, y, cz + sin0 * inner, innerColor);
            vertex(c, m, cx + cos0 * outer, y, cz + sin0 * outer, outerColor);
            vertex(c, m, cx + cos1 * outer, y, cz + sin1 * outer, outerColor);
            vertex(c, m, cx + cos1 * inner, y, cz + sin1 * inner, innerColor);
            cos0 = cos1;
            sin0 = sin1;
        }
    }

    /** Filled disc on the plane {@code y} (centre colour fading to edge colour). */
    public static void disc(double cx, double y, double cz, double radius, int segments, int centerColor, int edgeColor) {
        if (!ready() || segments < 3) {
            return;
        }
        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = quads();
        double step = Math.PI * 2.0 / segments;
        for (int i = 0; i < segments; i++) {
            double a0 = i * step;
            double a1 = (i + 1) * step;
            vertex(c, m, cx, y, cz, centerColor);
            vertex(c, m, cx + Math.cos(a0) * radius, y, cz + Math.sin(a0) * radius, edgeColor);
            vertex(c, m, cx + Math.cos(a1) * radius, y, cz + Math.sin(a1) * radius, edgeColor);
            vertex(c, m, cx, y, cz, centerColor);
        }
    }

    /**
     * Camera-facing quad ("billboard") centred on a world position. {@code size}
     * is the half extent in blocks. Needs the camera yaw/pitch in degrees.
     */
    public static void billboard(double x, double y, double z, double size, float cameraYawDeg, float cameraPitchDeg, int color) {
        if (!ready()) {
            return;
        }
        double yaw = Math.toRadians(cameraYawDeg);
        double pitch = Math.toRadians(cameraPitchDeg);
        // Camera right and up vectors.
        double rx = Math.cos(yaw);
        double rz = Math.sin(yaw);
        double ux = Math.sin(yaw) * Math.sin(pitch);
        double uy = Math.cos(pitch);
        double uz = -Math.cos(yaw) * Math.sin(pitch);
        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = quads();
        vertex(c, m, x - rx * size - ux * size, y - uy * size, z - rz * size - uz * size, color);
        vertex(c, m, x + rx * size - ux * size, y - uy * size, z + rz * size - uz * size, color);
        vertex(c, m, x + rx * size + ux * size, y + uy * size, z + rz * size + uz * size, color);
        vertex(c, m, x - rx * size + ux * size, y + uy * size, z - rz * size + uz * size, color);
    }

    /**
     * Vertical-ish ribbon between two points with a width and per-end colour.
     * Used by player trails: call once per consecutive pair of trail points.
     */
    public static void ribbon(double x1, double y1, double z1, double x2, double y2, double z2,
                              double halfWidth, int color1, int color2) {
        if (!ready()) {
            return;
        }
        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = quads();
        // Two crossed quads (vertical and horizontal) so the ribbon is visible from every angle.
        vertex(c, m, x1, y1 - halfWidth, z1, color1);
        vertex(c, m, x1, y1 + halfWidth, z1, color1);
        vertex(c, m, x2, y2 + halfWidth, z2, color2);
        vertex(c, m, x2, y2 - halfWidth, z2, color2);

        double dx = x2 - x1;
        double dz = z2 - z1;
        double len = Math.sqrt(dx * dx + dz * dz);
        double nx = len > 1.0e-6 ? -dz / len * halfWidth : halfWidth;
        double nz = len > 1.0e-6 ? dx / len * halfWidth : 0.0;
        vertex(c, m, x1 - nx, y1, z1 - nz, color1);
        vertex(c, m, x1 + nx, y1, z1 + nz, color1);
        vertex(c, m, x2 + nx, y2, z2 + nz, color2);
        vertex(c, m, x2 - nx, y2, z2 - nz, color2);
    }

    /** Cone with its tip up (China hat): base ring at {@code baseY}, tip {@code height} above. */
    public static void cone(double cx, double baseY, double cz, double radius, double height, int segments,
                            int baseColor, int tipColor) {
        if (!ready() || segments < 3) {
            return;
        }
        Matrix4f m = poseStack.last().pose();
        VertexConsumer c = quads();
        double step = Math.PI * 2.0 / segments;
        double tipY = baseY + height;
        for (int i = 0; i < segments; i++) {
            double a0 = i * step;
            double a1 = (i + 1) * step;
            // Triangle drawn as a degenerate quad (tip vertex repeated).
            vertex(c, m, cx, tipY, cz, tipColor);
            vertex(c, m, cx + Math.cos(a0) * radius, baseY, cz + Math.sin(a0) * radius, baseColor);
            vertex(c, m, cx + Math.cos(a1) * radius, baseY, cz + Math.sin(a1) * radius, baseColor);
            vertex(c, m, cx, tipY, cz, tipColor);
        }
    }

    /** Convenience: colour with its alpha scaled (used for fade-out animations). */
    public static int fade(int color, float alpha) {
        return ColorUtils.mulAlpha(color, alpha);
    }
}
