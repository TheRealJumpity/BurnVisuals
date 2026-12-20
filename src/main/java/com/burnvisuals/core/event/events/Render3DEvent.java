package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;

/**
 * Posted every frame after the world has been rendered. The pose stack is
 * camera-relative (origin at the camera position). A single instance is reused.
 */
public final class Render3DEvent extends Event {
    public static final Render3DEvent INSTANCE = new Render3DEvent();

    private PoseStack poseStack;
    private MultiBufferSource buffers;
    private double cameraX;
    private double cameraY;
    private double cameraZ;
    private float partialTick;

    private Render3DEvent() {
    }

    public Render3DEvent set(PoseStack poseStack, MultiBufferSource buffers,
                             double cameraX, double cameraY, double cameraZ, float partialTick) {
        this.poseStack = poseStack;
        this.buffers = buffers;
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.cameraZ = cameraZ;
        this.partialTick = partialTick;
        return this;
    }

    public PoseStack poseStack() {
        return poseStack;
    }

    public MultiBufferSource buffers() {
        return buffers;
    }

    public double cameraX() {
        return cameraX;
    }

    public double cameraY() {
        return cameraY;
    }

    public double cameraZ() {
        return cameraZ;
    }

    public float partialTick() {
        return partialTick;
    }
}
