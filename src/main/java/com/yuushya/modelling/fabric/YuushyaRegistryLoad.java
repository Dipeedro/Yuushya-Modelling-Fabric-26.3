package com.yuushya.modelling.fabric;

import com.yuushya.modelling.gui.engrave.EngraveBlockResultLoader;
import com.yuushya.modelling.gui.engrave.EngraveItemResultLoader;
import com.yuushya.modelling.gui.engrave.EngraveTextResultLoader;
import net.minecraft.core.RegistryAccess;

/** Equivalente ao RegistryEvent.load do NeoForge (DataMapsUpdatedEvent). */
public final class YuushyaRegistryLoad {
   private YuushyaRegistryLoad() {
   }

   public static void load(RegistryAccess registryAccess) {
      EngraveBlockResultLoader.SHOWBLOCK_ITEM_MAP.clear();
      EngraveItemResultLoader.ITEMBLOCK_ITEM_MAP.clear();
      EngraveTextResultLoader.TEXTBLOCK_ITEM_MAP.clear();
      EngraveBlockResultLoader.load(registryAccess);
      EngraveItemResultLoader.load(registryAccess);
      EngraveTextResultLoader.load(registryAccess);
   }
}
