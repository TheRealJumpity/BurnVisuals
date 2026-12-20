package com.burnvisuals.module.hud;

import java.util.ArrayList;
import java.util.List;

/** Rolling client frame-rate samples and derived performance statistics. */
public final class PerformanceMonitor {
    private static final int CAPACITY = 48;
    private static final int SAMPLE_EVERY_FRAMES = 6;

    private final int[] samples = new int[CAPACITY];
    private int nextIndex;
    private int size;
    private int framesSinceSample;

    /** Called from the HUD render path; stores a sample several frames apart. */
    public void recordFrame(int currentFps) {
        if (++framesSinceSample < SAMPLE_EVERY_FRAMES) return;
        framesSinceSample = 0;
        samples[nextIndex] = Math.max(0, Math.min(1000, currentFps));
        nextIndex = (nextIndex + 1) % CAPACITY;
        if (size < CAPACITY) size++;
    }

    public List<Integer> samples() {
        List<Integer> ordered = new ArrayList<>(size);
        int first = (nextIndex - size + CAPACITY) % CAPACITY;
        for (int i = 0; i < size; i++) ordered.add(samples[(first + i) % CAPACITY]);
        return ordered;
    }

    public int averageFps() {
        if (size == 0) return 0;
        long total = 0;
        for (int value : samples) total += value;
        return (int) Math.round(total / (double) size);
    }

    public int minimumFps() {
        if (size == 0) return 0;
        int minimum = Integer.MAX_VALUE;
        for (int i = 0; i < size; i++) minimum = Math.min(minimum, samples[i]);
        return minimum;
    }

    public int maximumFps() {
        if (size == 0) return 0;
        int maximum = 0;
        for (int i = 0; i < size; i++) maximum = Math.max(maximum, samples[i]);
        return maximum;
    }

    public double averageFrameTimeMs() {
        int average = averageFps();
        return average <= 0 ? 0.0 : 1000.0 / average;
    }
}
