package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;

import net.minecraft.client.gui.GuiGraphics;

/** Posted every frame while the in-game HUD is drawn. A single instance is reused. */
public final class Render2DEvent extends Event {
    public static final Render2DEvent INSTANCE = new Render2DEvent();

    private GuiGraphics graphics;
    private float partialTick;

    private Render2DEvent() {
    }

    public Render2DEvent set(GuiGraphics graphics, float partialTick) {
        this.graphics = graphics;
        this.partialTick = partialTick;
        return this;
    }

    public GuiGraphics graphics() {
        return graphics;
    }

    public float partialTick() {
        return partialTick;
    }
}
