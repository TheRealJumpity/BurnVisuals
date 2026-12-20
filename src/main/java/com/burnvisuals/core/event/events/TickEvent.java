package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;

/** Posted once per client tick (20 times per second) after the vanilla tick. */
public final class TickEvent extends Event {
    public static final TickEvent INSTANCE = new TickEvent();

    private TickEvent() {
    }
}
