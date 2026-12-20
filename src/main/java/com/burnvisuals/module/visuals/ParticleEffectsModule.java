package com.burnvisuals.module.visuals;

import com.burnvisuals.module.Category;
import com.burnvisuals.module.Module;
import com.burnvisuals.module.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Lightweight cosmetic particles emitted around the local player while moving. */
public final class ParticleEffectsModule extends Module {
    private final Setting.ModeValue style = add(new Setting.ModeValue("particle_effect_style", "End Rod",
            "End Rod", "Flame", "Cloud", "Heart", "Portal"));
    private final Setting.NumberValue amount = add(new Setting.NumberValue("particle_effect_amount", 2, 1, 6, 1));
    private int tick;

    public ParticleEffectsModule() { super("particle_effects", Category.VISUALS, 0); }

    @Override public void onTick() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null) return;
        if (++tick % 2 != 0) return;
        var velocity = client.player.getDeltaMovement();
        if (velocity.horizontalDistanceSqr() < 0.0025) return;
        ParticleOptions particle = switch (style.get()) {
            case "Flame" -> ParticleTypes.FLAME;
            case "Cloud" -> ParticleTypes.CLOUD;
            case "Heart" -> ParticleTypes.HEART;
            case "Portal" -> ParticleTypes.PORTAL;
            default -> ParticleTypes.END_ROD;
        };
        for (int i = 0; i < amount.get().intValue(); i++) {
            double x = client.player.getX() + (client.level.random.nextDouble() - 0.5) * 0.55;
            double y = client.player.getY() + 0.12 + client.level.random.nextDouble() * 0.55;
            double z = client.player.getZ() + (client.level.random.nextDouble() - 0.5) * 0.55;
            client.level.addParticle(particle, x, y, z, 0.0, 0.025, 0.0);
        }
    }
}