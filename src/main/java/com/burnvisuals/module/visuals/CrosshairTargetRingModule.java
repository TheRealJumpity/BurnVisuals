package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Draws a configurable ring around the crosshair while an entity is targeted. */
public final class CrosshairTargetRingModule extends Module {
    private final Setting.NumberValue radius =
            add(new Setting.NumberValue("target_ring_radius", 8.0, 4.0, 18.0, 1.0));
    private final Setting.NumberValue thickness =
            add(new Setting.NumberValue("target_ring_thickness", 1.5, 1.0, 4.0, 0.5));
    private final Setting.ColorValue color =
            add(new Setting.ColorValue("target_ring_color", 0xFF00E5FF));

    public CrosshairTargetRingModule() {
        super("target_ring", Category.VISUALS, 0);
    }

    public float radius() { return radius.get().floatValue(); }
    public float thickness() { return thickness.get().floatValue(); }
    public int color() { return color.get(); }
}
