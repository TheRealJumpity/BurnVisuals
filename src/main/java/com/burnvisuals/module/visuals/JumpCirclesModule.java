package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Expanding ground ring emitted locally when the player jumps. */
public final class JumpCirclesModule extends Module {
    private final Setting.NumberValue radius = add(new Setting.NumberValue("jump_circle_radius", 1.4, 0.5, 3.0, 0.1));
    private final Setting.NumberValue duration = add(new Setting.NumberValue("jump_circle_duration", 850, 250, 1800, 50));
    private final Setting.ColorValue color = add(new Setting.ColorValue("jump_circle_color", 0xFFFF7A18));

    public JumpCirclesModule() {
        super("jump_circles", Category.VISUALS, 0);
        setEnabled(true);
    }
    public float radius() { return radius.get().floatValue(); }
    public long durationMs() { return duration.get().longValue(); }
    public int color() { return color.get(); }
}
