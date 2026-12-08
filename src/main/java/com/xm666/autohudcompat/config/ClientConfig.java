package com.xm666.autohudcompat.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_STAMINA_COMPATIBILITY;
    public static final ModConfigSpec.BooleanValue FORCE_HIDDEN_HUNGER_COMPATIBILITY;
    public static final ModConfigSpec.BooleanValue STICK_STAMINA_TO_BOTTOM;
    public static final ModConfigSpec.IntValue STAMINA_BOTTOM_DISTANCE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_STAMINA_COMPATIBILITY = builder
                .comment("Enable AutoHud compatibility for ParCool's stamina bar.")
                .define("enableStaminaCompatibility", true);
        FORCE_HIDDEN_HUNGER_COMPATIBILITY = builder
                .comment("Treat the hunger bar as hidden even when Well Seasoned is not installed.")
                .define("forceHiddenHungerCompatibility", false);
        STICK_STAMINA_TO_BOTTOM = builder
                .comment("Keep ParCool's stamina bar near the bottom when the hunger bar is hidden.")
                .define("stickStaminaToBottom", false);
        STAMINA_BOTTOM_DISTANCE = builder
                .comment("Distance in pixels between the stamina bar and the bottom of the screen.")
                .defineInRange("staminaBottomDistance", 4, 0, 64);
        SPEC = builder.build();
    }
}
