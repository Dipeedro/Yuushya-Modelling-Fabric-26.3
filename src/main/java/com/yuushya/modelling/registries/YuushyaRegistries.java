package com.yuushya.modelling.registries;

public class YuushyaRegistries {
   public static void register() {
      // Ordem importa: itens de bloco e block entities referenciam os blocos
      BlockRegistry.register();
      DataComponentRegistry.register();
      ItemRegistry.register();
      BlockEntityRegistry.register();
      MenuRegistry.register();
      GroupRegistry.register();
   }
}
