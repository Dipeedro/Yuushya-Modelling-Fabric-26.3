package com.yuushya.modelling.gui.engrave;

import com.yuushya.modelling.gui.AbstractEngraveScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class EngraveScreen extends AbstractEngraveScreen<EngraveMenu> {
   public EngraveScreen(EngraveMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
   }
}
