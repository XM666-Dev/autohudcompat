package com.xm666.autohudcompat.mixin.client;

import com.alrex.parcool.client.hud.impl.LightStaminaHUD;
import com.alrex.parcool.common.attachment.common.Parkourability;
import com.alrex.parcool.common.attachment.common.ReadonlyStamina;
import com.xm666.autohudcompat.client.ParCoolCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightStaminaHUD.class, remap = false)
public abstract class LightStaminaHUDMixin {
    @Shadow
    private long lastStaminaChangedTick;

    @Inject(method = "render", at = @At("HEAD"))
    private void autohudcompat$keepVisibleWhenNotFull(
            GuiGraphics graphics,
            Parkourability parkourability,
            ReadonlyStamina stamina,
            float partialTick,
            CallbackInfo callbackInfo) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && ParCoolCompat.shouldKeepStaminaRendering()) {
            lastStaminaChangedTick = player.level().getGameTime();
        }
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderColor(FFFF)V"),
            index = 3)
    private float autohudcompat$applyTransitionAlpha(float originalAlpha) {
        return originalAlpha * ParCoolCompat.getStaminaTransitionAlpha();
    }

    @Redirect(
            method = "render",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/Gui;rightHeight:I",
                    ordinal = 0, opcode = Opcodes.GETFIELD))
    private int autohudcompat$ignoreHiddenHungerHeight(Gui gui) {
        return ParCoolCompat.getStaminaRightHeight(gui.rightHeight);
    }
}
