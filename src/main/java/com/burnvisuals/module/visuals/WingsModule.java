package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Cosmetic feather wings rendered on the local player. */
public final class WingsModule extends Module {
    private final Setting.NumberValue size = add(new Setting.NumberValue("wings_size", 1.0, 0.5, 1.8, 0.05));
    private final Setting.ColorValue color = add(new Setting.ColorValue("wings_color", 0xFF65B8FF));
    public WingsModule() { super("wings", Category.VISUALS, 0); }
    public double size() { return size.get(); }
    public int color() { return color.get(); }
}