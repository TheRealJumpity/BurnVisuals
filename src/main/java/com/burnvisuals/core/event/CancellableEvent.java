package com.burnvisuals.core.event;

/**
 * An event whose default behaviour can be suppressed by a listener.
 */
public abstract class CancellableEvent extends Event {
    private boolean cancelled;

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    /** Must be called by the poster before each reuse of a cached instance. */
    public void reset() {
        this.cancelled = false;
    }
}
