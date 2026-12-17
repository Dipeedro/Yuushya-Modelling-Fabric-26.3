package com.yuushya.modelling;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Yuushya {
   public static final String MOD_ID = "yuushya";
   public static final String MOD_ID_USED = "yuushya_modelling";
   public static final Logger LOG_LOGGER = LogManager.getLogger("yuushya");
   public static final org.slf4j.Logger SLF_LOGGER = LogUtils.getLogger();

   public static Identifier id(String name) {
      return Identifier.fromNamespaceAndPath(MOD_ID_USED, name);
   }

   public static Identifier yuushyaId(String name) {
      return Identifier.fromNamespaceAndPath(MOD_ID, name);
   }
}
