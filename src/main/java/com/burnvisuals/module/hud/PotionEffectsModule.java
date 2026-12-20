package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the number of active potion and status effects. */
public final class PotionEffectsModule extends Module {
    public PotionEffectsModule() {
        super("potion_effects", Category.HUD, 0);
        setEnabled(true);
    }
}
