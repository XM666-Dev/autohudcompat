package com.xm666.autohudcompat;

import com.mojang.logging.LogUtils;
import com.xm666.autohudcompat.client.ParCoolCompat;
import com.xm666.autohudcompat.config.ClientConfig;
import com.xm666.autohudcompat.config.ClientConfigScreen;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(AutoHudCompat.MODID)
public class AutoHudCompat {
    public static final String MODID = "autohudcompat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AutoHudCompat() {
        if (!FMLEnvironment.dist.isClient()) return;
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ClientConfigScreen.register();
        if (ModList.get().isLoaded("parcool")) {
            MinecraftForge.EVENT_BUS.register(ParCoolCompat.class);
        }
    }
}
