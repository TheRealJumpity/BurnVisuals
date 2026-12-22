package com.burnvisuals.render;

import org.joml.Matrix3x2f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * GPU shape drawing. Every shape is a single quad rendered by
 * {@code burnvisuals:core/shape} which evaluates a rounded-rectangle signed
 * distance field per pixel, so edges are perfectly anti-aliased at any GUI
 * scale, with no stair-stepping.
 *
 * <p>Shapes are submitted through the vanilla GUI render state, so they keep
 * the correct draw order, scissor clipping and pose transform.
 */
public final class Shapes {
    public static final int MODE_FILL = 0;
    public static final int MODE_OUTLINE = 1;
    public static final int MODE_GLOW = 2;
    public static final int MODE_SHADOW = 3;

    public static final RenderPipeline SHAPE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
                    .withLocation(id("pipeline/shape"))
                    .withVertexShader(id("core/shape"))
                    .withFragmentShader(id("core/shape"))
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withVertexFormat(DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());

    private Shapes() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("burnvisuals", path);
    }

    /**
     * Submits one shape.
     *
     * @param qx0 quad left   (the quad may be larger than the shape, e.g. for glow)
     * @param cx  shape centre x
     * @param halfW half width of the shape itself
     * @param colors corner colours in order top-left, top-right, bottom-right, bottom-left
     */
    public static void submit(GuiGraphics g, float qx0, float qy0, float qx1, float qy1,
                              float cx, float cy, float halfW, float halfH,
                              float radius, float thickness, int mode,
                              int cTL, int cTR, int cBR, int cBL) {
        if (qx1 <= qx0 || qy1 <= qy0) {
            return;
        }
        Matrix3x2f pose = new Matrix3x2f(g.pose());
        ScreenRectangle scissor = g.scissorStack.peek();
        ScreenRectangle bounds = bounds(qx0, qy0, qx1, qy1, pose, scissor);
        g.guiRenderState.submitGuiElement(new Element(pose, qx0, qy0, qx1, qy1, cx, cy, halfW, halfH,
                radius, thickness, mode, cTL, cTR, cBR, cBL, scissor, bounds));
    }

    @Nullable
    private static ScreenRectangle bounds(float x0, float y0, float x1, float y1, Matrix3x2f pose, @Nullable ScreenRectangle scissor) {
        int ix0 = (int) Math.floor(x0);
        int iy0 = (int) Math.floor(y0);
        int ix1 = (int) Math.ceil(x1);
        int iy1 = (int) Math.ceil(y1);
        ScreenRectangle rect = new ScreenRectangle(ix0, iy0, ix1 - ix0, iy1 - iy0).transformMaxBounds(pose);
        return scissor != null ? scissor.intersection(rect) : rect;
    }

    private static int quarter(float value, int max) {
        int q = Math.round(value * 4f);
        return q < 0 ? 0 : Math.min(q, max);
    }

    private static final class Element implements GuiElementRenderState {
        private final Matrix3x2f pose;
        private final float qx0;
        private final float qy0;
        private final float qx1;
        private final float qy1;
        private final float cx;
        private final float cy;
        private final int halfWq;
        private final int halfHq;
        private final int packedRadiusMode;
        private final int thicknessQ;
        private final int cTL;
        private final int cTR;
        private final int cBR;
        private final int cBL;
        private final ScreenRectangle scissor;
        private final ScreenRectangle bounds;

        Element(Matrix3x2f pose, float qx0, float qy0, float qx1, float qy1, float cx, float cy,
                float halfW, float halfH, float radius, float thickness, int mode,
                int cTL, int cTR, int cBR, int cBL,
                @Nullable ScreenRectangle scissor, @Nullable ScreenRectangle bounds) {
            this.pose = pose;
            this.qx0 = qx0;
            this.qy0 = qy0;
            this.qx1 = qx1;
            this.qy1 = qy1;
            this.cx = cx;
            this.cy = cy;
            this.halfWq = quarter(halfW, 32000);
            this.halfHq = quarter(halfH, 32000);
            this.packedRadiusMode = quarter(radius, 0xFFF) | (mode & 7) << 12;
            this.thicknessQ = quarter(thickness, 32000);
            this.cTL = cTL;
            this.cTR = cTR;
            this.cBR = cBR;
            this.cBL = cBL;
            this.scissor = scissor;
            this.bounds = bounds;
        }

        @Override
        public void buildVertices(VertexConsumer vc) {
            vertex(vc, qx0, qy0, cTL);
            vertex(vc, qx0, qy1, cBL);
            vertex(vc, qx1, qy1, cBR);
            vertex(vc, qx1, qy0, cTR);
        }

        private void vertex(VertexConsumer vc, float x, float y, int color) {
            vc.addVertexWith2DPose(pose, x, y)
                    .setColor(color)
                    .setUv(x - cx, y - cy)
                    .setUv1(halfWq, halfHq)
                    .setUv2(packedRadiusMode, thicknessQ)
                    .setNormal(0f, 0f, 1f);
        }

        @Override
        public RenderPipeline pipeline() {
            return SHAPE;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        @Nullable
        public ScreenRectangle scissorArea() {
            return scissor;
        }

        @Override
        @Nullable
        public ScreenRectangle bounds() {
            return bounds;
        }
    }
}
