package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Compact compass and heading display. */
public final class CompassModule extends Module {
    private final Setting.BooleanValue showDegrees = add(new Setting.BooleanValue("compass_degrees", true));

    public CompassModule() {
        super("compass", Category.HUD, 0);
        setEnabled(true);
    }

    public boolean showDegrees() { return showDegrees.get(); }
}
