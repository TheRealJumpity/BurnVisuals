package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Displays the current Minecraft dimension. */
public final class DimensionModule extends Module {
    private final Setting.ModeValue format =
            add(new Setting.ModeValue("dimension_format", "Full", "Full", "Short"));

    public DimensionModule() {
        super("dimension", Category.WORLD, 0);
        setEnabled(true);
    }

    public boolean shortName() {
        return "Short".equals(format.get());
    }
}
