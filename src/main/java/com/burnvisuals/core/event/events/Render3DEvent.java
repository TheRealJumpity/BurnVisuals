package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;
import com.mojang.blaze3d.vertex.PoseStack;

/** Posted every frame after the world has been rendered. A single instance is reused. */
public final class Render3DEvent extends Event {
    public static final Render3DEvent INSTANCE = new Render3DEvent();

    private PoseStack poseStack;
    private float partialTick;

    private Render3DEvent() {
    }

    public Render3DEvent set(PoseStack poseStack, float partialTick) {
        this.poseStack = poseStack;
        this.partialTick = partialTick;
        return this;
    }

    public PoseStack poseStack() {
        return poseStack;
    }

    public float partialTick() {
        return partialTick;
    }
}
