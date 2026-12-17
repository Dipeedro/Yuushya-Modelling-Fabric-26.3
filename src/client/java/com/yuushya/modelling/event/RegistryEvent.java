package com.yuushya.modelling.event;

import com.yuushya.modelling.fabric.YuushyaRegistryLoad;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.core.RegistryAccess;

/**
 * NeoForge disparava DataMapsUpdatedEvent; no Fabric recarregamos as receitas
 * de engrave ao entrar no mundo (join) e via pacote ReloadModel.
 */
public class RegistryEvent {
   public static void register() {
      ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
         if (client.level != null) {
            load(client.level.registryAccess());
         }
      });
   }

   public static void load(RegistryAccess registryAccess) {
      YuushyaRegistryLoad.load(registryAccess);
   }
}
