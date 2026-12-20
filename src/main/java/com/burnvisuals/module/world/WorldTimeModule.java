package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the current in-game world time. */
public final class WorldTimeModule extends Module {
    public WorldTimeModule() {
        super("world_time", Category.WORLD, 0);
        setEnabled(true);
    }
}
