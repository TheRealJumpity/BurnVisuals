package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.CancellableEvent;

/** Posted for mouse button presses/releases. */
public final class MouseEvent extends CancellableEvent {
    public static final MouseEvent INSTANCE = new MouseEvent();

    private int button;
    private int action;
    private int modifiers;

    private MouseEvent() {
    }

    public MouseEvent set(int button, int action, int modifiers) {
        reset();
        this.button = button;
        this.action = action;
        this.modifiers = modifiers;
        return this;
    }

    public int button() {
        return button;
    }

    public int action() {
        return action;
    }

    public int modifiers() {
        return modifiers;
    }

    public boolean isPress() {
        return action == KeyEvent.PRESS;
    }

    public boolean isRelease() {
        return action == KeyEvent.RELEASE;
    }
}
