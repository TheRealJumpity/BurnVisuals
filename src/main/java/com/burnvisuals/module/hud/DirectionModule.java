package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the direction the local player is facing. */
public final class DirectionModule extends Module {
    public DirectionModule() {
        super("direction", Category.HUD, 0);
        setEnabled(true);
    }
}
