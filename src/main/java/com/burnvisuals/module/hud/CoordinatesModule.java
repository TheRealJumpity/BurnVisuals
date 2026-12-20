package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the local player's block coordinates. */
public final class CoordinatesModule extends Module {
    public CoordinatesModule() {
        super("coordinates", Category.HUD, 0);
        setEnabled(true);
    }
}
