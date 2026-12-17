package com.yuushya.modelling.fabric;

import com.yuushya.modelling.command.YuushyaCommands;
import com.yuushya.modelling.network.YuushyaModellingNetwork;
import com.yuushya.modelling.registries.YuushyaRegistries;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class YuushyaFabric implements ModInitializer {
    public static final String MOD_ID = "yuushya_modelling";
    public static final Logger LOGGER = LoggerFactory.getLogger("yuushya");

    @Override
    public void onInitialize() {
        YuushyaRegistries.register();
        YuushyaModellingNetwork.register();
        YuushyaCommands.register();
        LOGGER.info("Yuushya Modelling Fabric port (fase 2) loaded");
    }
}
