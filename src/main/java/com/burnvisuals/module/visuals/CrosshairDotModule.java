package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Adds a configurable accent marker at the centre of the vanilla crosshair. */
public final class CrosshairDotModule extends Module {
    private final Setting.NumberValue radius =
            add(new Setting.NumberValue("crosshair_dot_radius", 1.5, 1.0, 4.0, 0.5));
    private final Setting.ModeValue shape =
            add(new Setting.ModeValue("crosshair_dot_shape", "Circle", "Circle", "Square"));
    private final Setting.ColorValue color =
            add(new Setting.ColorValue("crosshair_dot_color", 0xFF00E5FF));
    private final Setting.BooleanValue outline =
            add(new Setting.BooleanValue("crosshair_dot_outline", true));

    public CrosshairDotModule() {
        super("crosshair_dot", Category.VISUALS, 0);
    }

    public float radius() {
        return radius.get().floatValue();
    }

    public boolean square() {
        return "Square".equals(shape.get());
    }

    public int color() {
        return color.get();
    }

    public boolean outline() { return outline.get(); }
}
