package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the player's current horizontal movement speed. */
public final class SpeedModule extends Module {
    public SpeedModule() {
        super("speed", Category.HUD, 0);
        setEnabled(true);
    }
}
