package com.burnvisuals.module.hud;

import java.util.ArrayDeque;
import java.util.Deque;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.ModuleIds;

/** Tracks recent local mouse presses for a compact clicks-per-second widget. */
public final class CpsModule extends Module {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    public CpsModule() {
        super(ModuleIds.CPS, Category.HUD, 0);
        setEnabled(true);
    }

    public static synchronized void recordClick(int button, int action) {
        if (action != org.lwjgl.glfw.GLFW.GLFW_PRESS) return;
        long now = System.currentTimeMillis();
        Deque<Long> target = button == 0 ? LEFT : button == 1 ? RIGHT : null;
        if (target == null) return;
        target.addLast(now);
        trim(target, now);
    }

    private static void trim(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) clicks.removeFirst();
        while (clicks.size() > 32) clicks.removeFirst();
    }

    private static int count(Deque<Long> clicks) {
        long now = System.currentTimeMillis();
        trim(clicks, now);
        return clicks.size();
    }

    public static synchronized int leftCps() { return count(LEFT); }
    public static synchronized int rightCps() { return count(RIGHT); }
}
