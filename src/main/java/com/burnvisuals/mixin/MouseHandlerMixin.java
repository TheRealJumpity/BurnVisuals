package com.burnvisuals.mixin;

import com.burnvisuals.module.hud.CpsModule;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures local mouse presses for the client-only CPS display. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void burnvisuals$recordCps(long windowPointer, int button, int action, int modifiers, CallbackInfo ci) {
        CpsModule.recordClick(button, action);
    }
}
