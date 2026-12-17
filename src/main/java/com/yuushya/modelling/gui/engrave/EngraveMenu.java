package com.yuushya.modelling.gui.engrave;

import com.yuushya.modelling.gui.AbstractEngraveMenu;
import com.yuushya.modelling.registries.MenuRegistry;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;

public class EngraveMenu extends AbstractEngraveMenu {
   public EngraveMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
      this(containerId, playerInventory, ContainerLevelAccess.NULL);
   }

   public EngraveMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
      super(MenuRegistry.EngraveMenu, containerId, playerInventory, access);
   }

   @Override
   protected List<EngraveBlockResult> getShowBlockRecipes() {
      return EngraveBlockResultLoader.SHOWBLOCK_ITEM_MAP.values().stream().toList();
   }

   @Override
   protected List<EngraveItemResult> getItemBlockRecipes() {
      return EngraveItemResultLoader.ITEMBLOCK_ITEM_MAP.values().stream().toList();
   }

   @Override
   protected List<EngraveTextResult> getTextBlockRecipes() {
      return EngraveTextResultLoader.TEXTBLOCK_ITEM_MAP.values().stream().toList();
   }

   public MenuType<?> getType() {
      return MenuRegistry.EngraveMenu;
   }
}
