package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;
import net.minecraft.client.gui.screens.Screen;

/** Posted immediately before the client changes its current screen. */
public final class ScreenChangeEvent extends Event {
    public static final ScreenChangeEvent INSTANCE = new ScreenChangeEvent();

    private Screen screen;

    private ScreenChangeEvent() {
    }

    public ScreenChangeEvent set(Screen screen) {
        this.screen = screen;
        return this;
    }

    /** The screen being opened, or null when the current screen is closing. */
    public Screen screen() {
        return screen;
    }
}
