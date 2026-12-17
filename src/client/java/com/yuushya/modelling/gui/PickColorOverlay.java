package com.yuushya.modelling.gui;

import com.yuushya.modelling.registries.DataComponentRegistry;
import com.yuushya.modelling.registries.ItemRegistry;
import java.awt.Color;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import org.jetbrains.annotations.NotNull;

/**
 * HUD preview for the color picker: left square = live center color, right
 * square = stored color. Display only -- sampling happens in
 * CenterColorSampler after the level render; reading pixels here (HUD extract,
 * which runs before the level is drawn in 26.3) flickered and read black.
 */
public class PickColorOverlay implements HudElement {
   public void extractRenderState(@NotNull GuiGraphicsExtractor guiGraphics, @NotNull DeltaTracker deltaTracker) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel world = minecraft.level;
      Player player = minecraft.player;
      if (player != null && world != null && !minecraft.gui.hud.isHidden() && !player.isSpectator()) {
         ItemStack mainHandItem = player.getMainHandItem();
         if (mainHandItem.is(ItemRegistry.COLOR_PICKER_ITEM)) {
            int guiWidth = guiGraphics.guiWidth() / 2;
            int guiHeight = guiGraphics.guiHeight() / 2;
            int live = CenterColorSampler.getLiveColor();
            guiGraphics.fill(guiWidth - 35, guiHeight - 35, guiWidth - 10, guiHeight - 10, Color.LIGHT_GRAY.getRGB());
            if (live >= 0) {
               guiGraphics.fill(guiWidth - 33, guiHeight - 33, guiWidth - 12, guiHeight - 12, 0xFF000000 | live);
            }
            Integer stored = (Integer)mainHandItem.get(DataComponentRegistry.COLOR_DATA);
            if (stored != null) {
               guiGraphics.fill(guiWidth + 10, guiHeight - 35, guiWidth + 35, guiHeight - 10, Color.LIGHT_GRAY.getRGB());
               guiGraphics.fill(guiWidth + 12, guiHeight - 33, guiWidth + 33, guiHeight - 12, stored | 0xFF000000);
            }
         }
      }
   }
}
