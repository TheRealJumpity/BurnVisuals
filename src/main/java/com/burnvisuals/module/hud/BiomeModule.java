package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the registry name of the current biome. */
public final class BiomeModule extends Module {
    public BiomeModule() {
        super("biome", Category.HUD, 0);
        setEnabled(true);
    }
}
