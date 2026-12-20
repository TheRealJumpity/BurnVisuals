package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Displays the player's current chunk coordinates. */
public final class ChunkModule extends Module {
    private final Setting.BooleanValue showVertical =
            add(new Setting.BooleanValue("chunk_vertical", false));

    public ChunkModule() {
        super("chunk", Category.WORLD, 0);
        setEnabled(true);
    }

    public boolean showVertical() {
        return showVertical.get();
    }
}
