package com.xm666.autohudcompat;

import com.mojang.logging.LogUtils;
import com.xm666.autohudcompat.client.ParCoolCompat;
import com.xm666.autohudcompat.config.ClientConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(AutoHudCompat.MODID)
public class AutoHudCompat {
    public static final String MODID = "autohudcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AutoHudCompat(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        if (ModList.get().isLoaded("parcool")) {
            NeoForge.EVENT_BUS.register(ParCoolCompat.class);
        }
    }
}
