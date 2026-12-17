package com.yuushya.modelling.registries;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.gui.engrave.EngraveMenu;
import com.yuushya.modelling.gui.history.HistoryMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;

public class MenuRegistry {
   public static final MenuType<EngraveMenu> EngraveMenu = register(
      "engrave", (containerId, inventory) -> new EngraveMenu(containerId, inventory, ContainerLevelAccess.NULL)
   );
   public static final MenuType<HistoryMenu> HistoryMenu = register(
      "history", (containerId, inventory) -> new HistoryMenu(containerId, inventory, ContainerLevelAccess.NULL)
   );

   private static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> factory) {
      ResourceKey<MenuType<?>> key = ResourceKey.create(Registries.MENU, Yuushya.yuushyaId(name));
      return Registry.register(BuiltInRegistries.MENU, key, new MenuType<>(factory, FeatureFlags.DEFAULT_FLAGS));
   }

   public static void register() {
   }
}
