package com.burnvisuals.module.world;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;

/** Displays the player's current chunk coordinates. */
public final class ChunkModule extends Module {
    public ChunkModule() {
        super("chunk", Category.WORLD, 0);
        setEnabled(true);
    }
}
