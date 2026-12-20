package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.CancellableEvent;

/** Posted for every raw keyboard event (GLFW key code, press/release/repeat). */
public final class KeyEvent extends CancellableEvent {
    public static final int RELEASE = 0;
    public static final int PRESS = 1;
    public static final int REPEAT = 2;

    public static final KeyEvent INSTANCE = new KeyEvent();

    private int key;
    private int scanCode;
    private int action;
    private int modifiers;

    private KeyEvent() {
    }

    public KeyEvent set(int key, int scanCode, int action, int modifiers) {
        reset();
        this.key = key;
        this.scanCode = scanCode;
        this.action = action;
        this.modifiers = modifiers;
        return this;
    }

    public int key() {
        return key;
    }

    public int scanCode() {
        return scanCode;
    }

    public int action() {
        return action;
    }

    public int modifiers() {
        return modifiers;
    }

    public boolean isPress() {
        return action == PRESS;
    }

    public boolean isRelease() {
        return action == RELEASE;
    }
}
