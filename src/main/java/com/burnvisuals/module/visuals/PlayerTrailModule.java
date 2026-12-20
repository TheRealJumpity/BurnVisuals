package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** A configurable, local-only ribbon trail behind the player. */
public final class PlayerTrailModule extends Module {
    private final Setting.NumberValue length = add(new Setting.NumberValue("player_trail_length", 2.4, 0.6, 8.0, 0.2));
    private final Setting.NumberValue width = add(new Setting.NumberValue("player_trail_width", 0.12, 0.03, 0.4, 0.01));
    private final Setting.ColorValue color = add(new Setting.ColorValue("player_trail_color", 0xFF42C8FF));

    public PlayerTrailModule() { super("player_trail", Category.VISUALS, 0); }
    public double lengthSeconds() { return length.get(); }
    public double width() { return width.get(); }
    public int color() { return color.get(); }
}