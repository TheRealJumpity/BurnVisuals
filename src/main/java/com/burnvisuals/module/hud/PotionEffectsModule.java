package com.burnvisuals.module.hud;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Displays a configurable list of active effects with levels and remaining time. */
public final class PotionEffectsModule extends Module {
    private final Setting.NumberValue maxRows = add(new Setting.NumberValue("potion_effects_rows", 5, 1, 8, 1));

    public PotionEffectsModule() {
        super("potion_effects", Category.HUD, 0);
        setEnabled(true);
    }

    public int maxRows() { return maxRows.get().intValue(); }
}
