package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Cosmetic cone hat rendered above the local player's head. */
public final class ChinaHatModule extends Module {
    private final Setting.NumberValue radius = add(new Setting.NumberValue("china_hat_radius", 0.58, 0.25, 1.1, 0.03));
    private final Setting.NumberValue height = add(new Setting.NumberValue("china_hat_height", 0.38, 0.15, 0.8, 0.02));
    private final Setting.ColorValue color = add(new Setting.ColorValue("china_hat_color", 0xFFFF5555));
    public ChinaHatModule() { super("china_hat", Category.VISUALS, 0); }
    public double radius() { return radius.get(); }
    public double height() { return height.get(); }
    public int color() { return color.get(); }
}