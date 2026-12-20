package com.burnvisuals.module.setting;

import com.google.gson.JsonObject;

public abstract class Setting<T> {
    private final String id;
    private final String translationKey;
    private T value;

    protected Setting(String id, String translationKey, T initialValue) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Setting id cannot be blank");
        this.id = id;
        this.translationKey = translationKey == null ? id : translationKey;
        this.value = initialValue;
    }

    public final String id() { return id; }
    public final String translationKey() { return translationKey; }
    public final T get() { return value; }
    public final void set(T value) { this.value = validate(value); }
    protected T validate(T value) { return value; }
    public abstract void write(JsonObject json);
    public abstract void read(JsonObject json);

    public static final class BooleanValue extends Setting<Boolean> {
        public BooleanValue(String id, boolean initial) { super(id, "setting." + id, initial); }
        @Override public void write(JsonObject json) { json.addProperty(id(), get()); }
        @Override public void read(JsonObject json) { if (json.has(id()) && json.get(id()).isJsonPrimitive()) set(json.get(id()).getAsBoolean()); }
    }

    public static final class NumberValue extends Setting<Double> {
        private final double min, max, step;
        public NumberValue(String id, double initial, double min, double max, double step) {
            super(id, "setting." + id, initial);
            if (min > max || step <= 0) throw new IllegalArgumentException("Invalid number setting bounds");
            this.min = min; this.max = max; this.step = step;
            set(initial);
        }
        @Override protected Double validate(Double value) {
            if (value == null || !Double.isFinite(value)) return min;
            double clamped = Math.max(min, Math.min(max, value));
            return min + Math.round((clamped - min) / step) * step;
        }
        public double min() { return min; }
        public double max() { return max; }
        public double step() { return step; }
        @Override public void write(JsonObject json) { json.addProperty(id(), get()); }
        @Override public void read(JsonObject json) { if (json.has(id()) && json.get(id()).isJsonPrimitive()) set(json.get(id()).getAsDouble()); }
    }

    public static final class ModeValue extends Setting<String> {
        private final String[] modes;
        public ModeValue(String id, String initial, String... modes) {
            super(id, "setting." + id, initial);
            if (modes == null || modes.length == 0) throw new IllegalArgumentException("At least one mode is required");
            this.modes = modes.clone();
            set(initial);
        }
        public String[] modes() { return modes.clone(); }
        @Override protected String validate(String value) {
            if (value != null) for (String mode : modes) if (mode.equalsIgnoreCase(value)) return mode;
            return modes[0];
        }
        @Override public void write(JsonObject json) { json.addProperty(id(), get()); }
        @Override public void read(JsonObject json) { if (json.has(id()) && json.get(id()).isJsonPrimitive()) set(json.get(id()).getAsString()); }
    }

    public static final class ColorValue extends Setting<Integer> {
        public ColorValue(String id, int initial) { super(id, "setting." + id, initial); }
        @Override public void write(JsonObject json) { json.addProperty(id(), String.format("#%08X", get())); }
        @Override public void read(JsonObject json) {
            if (json.has(id()) && json.get(id()).isJsonPrimitive()) {
                try { set((int) Long.parseLong(json.get(id()).getAsString().replace("#", ""), 16)); }
                catch (RuntimeException ignored) { }
            }
        }
    }

    public static final class TextValue extends Setting<String> {
        private final int maxLength;
        public TextValue(String id, String initial, int maxLength) { super(id, "setting." + id, initial); this.maxLength = Math.max(1, maxLength); set(initial); }
        @Override protected String validate(String value) { return value == null ? "" : value.substring(0, Math.min(value.length(), maxLength)); }
        @Override public void write(JsonObject json) { json.addProperty(id(), get()); }
        @Override public void read(JsonObject json) { if (json.has(id()) && json.get(id()).isJsonPrimitive()) set(json.get(id()).getAsString()); }
    }
}
