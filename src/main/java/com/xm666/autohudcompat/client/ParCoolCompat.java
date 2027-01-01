package com.xm666.autohudcompat.client;

import com.alrex.parcool.common.capability.IStamina;
import com.alrex.parcool.common.capability.Parkourability;
import com.mojang.blaze3d.systems.RenderSystem;
import com.xm666.autohudcompat.config.ClientConfig;
import mod.crend.autohud.AutoHud;
import mod.crend.autohud.component.Components;
import mod.crend.autohud.render.AutoHudRenderer;
import mod.crend.autohud.render.ComponentRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;

public final class ParCoolCompat {
    private static final ResourceLocation STAMINA_LAYER =
            new ResourceLocation("parcool", "hud.stamina.host");
    private static final String WELL_SEASONED_MOD_ID = "well_seasoned";
    private static final int STAMINA_ICON_HEIGHT = 9;
    private static final int STATUS_BAR_ROW_HEIGHT = 10;

    private static boolean usingHungerTransform;
    private static boolean usingBottomTransform;
    private static boolean staminaWasNotFull;
    private static boolean useFadeTransition;
    private static double staminaAnimationOffset = 1.0;
    private static double staminaAnimationOffsetDelta;

    @SubscribeEvent
    public static void updateStaminaAppearance(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isStaminaCompatibilityEnabled()) {
            return;
        }

        boolean staminaNotFull = isStaminaNotFull();
        if (staminaNotFull && !staminaWasNotFull) {
            useFadeTransition = isHotbarVisible() || isExperienceBarVisible() || isHungerVisible();
            moveStaminaIn();
        } else if (staminaNotFull) {
            moveStaminaIn();
        } else {
            if (staminaWasNotFull) {
                useFadeTransition = isHotbarVisible() || isExperienceBarVisible() || isHungerVisible();
            }
            moveStaminaOut();
        }

        staminaWasNotFull = staminaNotFull;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void beforeStaminaRender(RenderGuiOverlayEvent.Pre event) {
        if (!isStaminaCompatibilityEnabled() || !STAMINA_LAYER.equals(event.getOverlay().id()) || event.isCanceled()) {
            return;
        }

        if (!ComponentRenderer.HUNGER.isActive()) {
            return;
        }

        if (shouldKeepStaminaRendering()) {
            beginStaminaTransform(event);
            return;
        }

        if (!ComponentRenderer.HUNGER.doRender()) {
            event.setCanceled(true);
            return;
        }

        ComponentRenderer.HUNGER.beginRender(event.getGuiGraphics());
        usingHungerTransform = true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void cleanupCanceledStaminaRender(RenderGuiOverlayEvent.Pre event) {
        if (STAMINA_LAYER.equals(event.getOverlay().id()) && event.isCanceled()) {
            endStaminaTransform(event.getGuiGraphics());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void afterStaminaRender(RenderGuiOverlayEvent.Post event) {
        if (STAMINA_LAYER.equals(event.getOverlay().id())) {
            endStaminaTransform(event.getGuiGraphics());
        }
    }

    private static void endStaminaTransform(net.minecraft.client.gui.GuiGraphics graphics) {
        if (usingHungerTransform) {
            ComponentRenderer.HUNGER.endRender(graphics);
            usingHungerTransform = false;
        }

        if (usingBottomTransform) {
            graphics.pose().popPose();
            usingBottomTransform = false;
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static void beginStaminaTransform(RenderGuiOverlayEvent.Pre event) {
        int rightHeight = ((ForgeGui) Minecraft.getInstance().gui).rightHeight;
        int bottomDistance = ClientConfig.STAMINA_BOTTOM_DISTANCE.get();
        int bottomOffset = Math.max(
                0, rightHeight - STAMINA_ICON_HEIGHT - bottomDistance);
        double hideProgress = Components.Hunger.offset
                + AutoHudRenderer.tickDelta * Components.Hunger.offsetDelta;
        hideProgress = Mth.clamp(hideProgress, 0.0, 1.0);

        double targetOffset;
        if (ClientConfig.STICK_STAMINA_TO_BOTTOM.get()) {
            targetOffset = bottomOffset * hideProgress;
        } else {
            targetOffset = isHungerActuallyRendered()
                    ? STATUS_BAR_ROW_HEIGHT * hideProgress
                    : 0.0;
        }
        double offscreenOffset = rightHeight + bottomDistance;
        double animationOffset = Mth.clamp(
                staminaAnimationOffset + AutoHudRenderer.tickDelta * staminaAnimationOffsetDelta,
                0.0,
                1.0);
        double renderOffset = useFadeTransition
                ? targetOffset
                : targetOffset + (offscreenOffset - targetOffset) * animationOffset;

        event.getGuiGraphics().pose().pushPose();
        event.getGuiGraphics().pose().translate(0, renderOffset, 0);
        usingBottomTransform = true;
    }

    private static boolean isStaminaNotFull() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }

        var parkourability = Parkourability.get(player);
        if (parkourability == null) return false;
        for (var action : parkourability.getList()) {
            if (action.wantsToShowStatusBar(player, parkourability)) {
                return true;
            }
        }

        IStamina stamina = IStamina.get(player);
        return stamina != null && stamina.get() < stamina.getActualMaxStamina();
    }

    public static boolean shouldKeepStaminaRendering() {
        return isStaminaCompatibilityEnabled()
                && (isStaminaNotFull() || staminaAnimationOffset < 1.0);
    }

    public static float getStaminaTransitionAlpha() {
        if (!isStaminaCompatibilityEnabled()) {
            return 1.0F;
        }

        if (!useFadeTransition) {
            return 1.0F;
        }

        double animationOffset = Mth.clamp(
                staminaAnimationOffset + AutoHudRenderer.tickDelta * staminaAnimationOffsetDelta,
                0.0,
                1.0);
        return (float) (1.0 - animationOffset);
    }

    public static int getStaminaRightHeight(int rightHeight) {
        if (isStaminaCompatibilityEnabled()
                && isHiddenHungerCompatibilityEnabled()
                && ComponentRenderer.HUNGER.doRender()) {
            return Math.max(0, rightHeight - STATUS_BAR_ROW_HEIGHT);
        }
        return rightHeight;
    }

    private static boolean isHotbarVisible() {
        return !ComponentRenderer.HOTBAR.isActive() || !Components.Hotbar.fullyHidden();
    }

    private static boolean isExperienceBarVisible() {
        return !ComponentRenderer.EXPERIENCE_BAR.isActive() || !Components.ExperienceBar.fullyHidden();
    }

    private static boolean isHungerVisible() {
        return !isHiddenHungerCompatibilityEnabled()
                && (!ComponentRenderer.HUNGER.isActive() || !Components.Hunger.fullyHidden());
    }

    private static boolean isHungerActuallyRendered() {
        return !isHiddenHungerCompatibilityEnabled() && ComponentRenderer.HUNGER.doRender();
    }

    private static boolean isStaminaCompatibilityEnabled() {
        return ClientConfig.ENABLE_STAMINA_COMPATIBILITY.get();
    }

    private static boolean isHiddenHungerCompatibilityEnabled() {
        return ClientConfig.FORCE_HIDDEN_HUNGER_COMPATIBILITY.get()
                || ModList.get().isLoaded(WELL_SEASONED_MOD_ID);
    }

    private static void moveStaminaIn() {
        if (AutoHud.config.animationNone()) {
            staminaAnimationOffset = 0.0;
            staminaAnimationOffsetDelta = 0.0;
            return;
        }

        staminaAnimationOffset = Math.max(0.0, staminaAnimationOffset + staminaAnimationOffsetDelta);
        double speed = Math.sqrt(0.01 + staminaAnimationOffset)
                * 0.1
                * AutoHud.config.animationSpeedMoveIn()
                * Components.Hunger.config.speedMultiplier();
        staminaAnimationOffsetDelta = staminaAnimationOffset - speed <= 0.0
                ? -staminaAnimationOffset
                : -speed;
    }

    private static void moveStaminaOut() {
        if (AutoHud.config.animationNone()) {
            staminaAnimationOffset = 1.0;
            staminaAnimationOffsetDelta = 0.0;
            return;
        }

        staminaAnimationOffset = Math.min(1.0, staminaAnimationOffset + staminaAnimationOffsetDelta);
        double speed = Math.sqrt(0.01 + staminaAnimationOffset)
                * 0.1
                * AutoHud.config.animationSpeedMoveOut()
                * Components.Hunger.config.speedMultiplier();
        staminaAnimationOffsetDelta = staminaAnimationOffset + speed >= 1.0
                ? 1.0 - staminaAnimationOffset
                : speed;
    }
}
