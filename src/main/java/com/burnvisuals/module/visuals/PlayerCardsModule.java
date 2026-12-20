package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;

/** Compact cards for nearby players who are directly visible to the local player. */
public final class PlayerCardsModule extends Module {
    private final Setting.NumberValue distance = add(new Setting.NumberValue("player_cards_distance", 48, 8, 128, 4));
    private final Setting.BooleanValue health = add(new Setting.BooleanValue("player_cards_health", true));
    public PlayerCardsModule() { super("player_cards", Category.VISUALS, 0); }
    public int maxDistance() { return distance.get().intValue(); }
    public boolean showHealth() { return health.get(); }
}
