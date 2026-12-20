package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the maximum local block light level at the player's position. */
public final class LightLevelModule extends Module {
    public LightLevelModule() {
        super("light_level", Category.WORLD, 0);
        setEnabled(true);
    }
}
