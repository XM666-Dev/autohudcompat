package com.xm666.autohudcompat.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue STICK_STAMINA_TO_BOTTOM;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        STICK_STAMINA_TO_BOTTOM = builder
                .comment("Keep ParCool's stamina bar near the bottom when the hunger bar is hidden.")
                .define("stickStaminaToBottom", false);
        SPEC = builder.build();
    }
}
