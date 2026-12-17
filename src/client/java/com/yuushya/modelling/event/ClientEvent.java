package com.yuushya.modelling.event;

import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntityRender;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntityRender;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntityRender;
import com.yuushya.modelling.gui.engrave.EngraveScreen;
import com.yuushya.modelling.gui.history.HistoryScreen;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.registries.MenuRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

public class ClientEvent {
   public static void register() {
      MenuScreens.register(MenuRegistry.EngraveMenu, EngraveScreen::new);
      MenuScreens.register(MenuRegistry.HistoryMenu, HistoryScreen::new);
      BlockEntityRendererRegistry.register(BlockEntityRegistry.SHOW_BLOCK_ENTITY, ShowBlockEntityRender::new);
      BlockEntityRendererRegistry.register(BlockEntityRegistry.ITEM_BLOCK_ENTITY, ItemBlockEntityRender::new);
      BlockEntityRendererRegistry.register(BlockEntityRegistry.TEXT_BLOCK_ENTITY, TextBlockEntityRender::new);
   }
}
