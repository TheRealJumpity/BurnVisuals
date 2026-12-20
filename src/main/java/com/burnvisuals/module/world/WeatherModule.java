package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Displays the current world weather state. */
public final class WeatherModule extends Module {
    private final Setting.ModeValue detail =
            add(new Setting.ModeValue("weather_detail", "Full", "Full", "Short"));

    public WeatherModule() {
        super("weather", Category.WORLD, 0);
        setEnabled(true);
    }

    public boolean shortLabel() {
        return "Short".equals(detail.get());
    }
}
