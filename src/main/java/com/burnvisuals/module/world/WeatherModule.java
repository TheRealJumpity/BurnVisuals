package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the current world weather state. */
public final class WeatherModule extends Module {
    public WeatherModule() {
        super("weather", Category.WORLD, 0);
        setEnabled(true);
    }
}
