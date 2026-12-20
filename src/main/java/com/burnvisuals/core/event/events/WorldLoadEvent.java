package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;

/** Posted when the client joins or leaves a world/server. */
public final class WorldLoadEvent extends Event {
    public static final WorldLoadEvent INSTANCE = new WorldLoadEvent();

    private boolean joined;

    private WorldLoadEvent() {
    }

    public WorldLoadEvent set(boolean joined) {
        this.joined = joined;
        return this;
    }

    /** True when a world was joined, false when the client disconnected. */
    public boolean joined() {
        return joined;
    }
}
