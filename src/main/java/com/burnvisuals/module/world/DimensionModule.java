package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the current Minecraft dimension. */
public final class DimensionModule extends Module {
    public DimensionModule() {
        super("dimension", Category.WORLD, 0);
        setEnabled(true);
    }
}
