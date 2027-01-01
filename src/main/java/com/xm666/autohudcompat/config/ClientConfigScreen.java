package com.xm666.autohudcompat.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;

public final class ClientConfigScreen {
    private ClientConfigScreen() {
    }

    public static void register() {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> create(parent)));
    }

    private static Screen create(Screen parent) {
        var builder = ConfigBuilder.create().setParentScreen(parent).setTitle(text("title"))
                .setSavingRunnable(ClientConfig.SPEC::save);
        var entries = builder.entryBuilder();
        var category0 = builder.getOrCreateCategory(text("section.autohudcompat.client.toml"));
        category0.addEntry(entries.startBooleanToggle(text("enableStaminaCompatibility"), ClientConfig.ENABLE_STAMINA_COMPATIBILITY.get())
                .setDefaultValue(ClientConfig.ENABLE_STAMINA_COMPATIBILITY.getDefault()).setTooltip(text("enableStaminaCompatibility.tooltip"))
                .setSaveConsumer(ClientConfig.ENABLE_STAMINA_COMPATIBILITY::set).build());
        category0.addEntry(entries.startBooleanToggle(text("forceHiddenHungerCompatibility"), ClientConfig.FORCE_HIDDEN_HUNGER_COMPATIBILITY.get())
                .setDefaultValue(ClientConfig.FORCE_HIDDEN_HUNGER_COMPATIBILITY.getDefault()).setTooltip(text("forceHiddenHungerCompatibility.tooltip"))
                .setSaveConsumer(ClientConfig.FORCE_HIDDEN_HUNGER_COMPATIBILITY::set).build());
        category0.addEntry(entries.startBooleanToggle(text("stickStaminaToBottom"), ClientConfig.STICK_STAMINA_TO_BOTTOM.get())
                .setDefaultValue(ClientConfig.STICK_STAMINA_TO_BOTTOM.getDefault()).setTooltip(text("stickStaminaToBottom.tooltip"))
                .setSaveConsumer(ClientConfig.STICK_STAMINA_TO_BOTTOM::set).build());
        category0.addEntry(entries.startIntField(text("staminaBottomDistance"), ClientConfig.STAMINA_BOTTOM_DISTANCE.get())
                .setMin(0).setMax(64)
                .setDefaultValue(ClientConfig.STAMINA_BOTTOM_DISTANCE.getDefault()).setTooltip(text("staminaBottomDistance.tooltip"))
                .setSaveConsumer(ClientConfig.STAMINA_BOTTOM_DISTANCE::set).build());
        return builder.build();
    }

    private static Component text(String key) {
        return Component.translatable("autohudcompat.configuration." + key);
    }
}
