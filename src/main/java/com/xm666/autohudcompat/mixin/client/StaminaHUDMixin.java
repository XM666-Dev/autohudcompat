package com.xm666.autohudcompat.mixin.client;

import com.alrex.parcool.client.hud.impl.StaminaHUD;
import com.xm666.autohudcompat.client.ParCoolCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = StaminaHUD.class, remap = false)
public abstract class StaminaHUDMixin {
    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderColor(FFFF)V"),
            index = 3)
    private float autohudcompat$applyTransitionAlpha(float originalAlpha) {
        return originalAlpha * ParCoolCompat.getStaminaTransitionAlpha();
    }
}
