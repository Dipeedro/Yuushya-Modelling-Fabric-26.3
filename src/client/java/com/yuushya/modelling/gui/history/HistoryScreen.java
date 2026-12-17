package com.yuushya.modelling.gui.history;

import com.yuushya.modelling.gui.AbstractEngraveScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class HistoryScreen extends AbstractEngraveScreen<HistoryMenu> {
   public HistoryScreen(HistoryMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
   }
}
