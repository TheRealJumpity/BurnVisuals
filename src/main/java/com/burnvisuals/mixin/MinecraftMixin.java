package com.burnvisuals.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.burnvisuals.core.event.EventBus;
import com.burnvisuals.core.event.events.ScreenChangeEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Bridges vanilla screen transitions into the BurnVisuals event system. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "setScreen", at = @At("HEAD"))
    private void burnvisuals$onScreenChange(Screen screen, CallbackInfo callback) {
        EventBus.get().post(ScreenChangeEvent.INSTANCE.set(screen));
    }
}
