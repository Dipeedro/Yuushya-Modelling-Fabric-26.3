package com.yuushya.modelling.utils;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class YuushyaBlit {
   public static void blit(GuiGraphicsExtractor guiGraphics, Identifier resourceLocation, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight) {
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, resourceLocation, x, y, uOffset, vOffset, uWidth, vHeight, 256, 256);
   }

   public static void blit(
      GuiGraphicsExtractor guiGraphics,
      Identifier resourceLocation,
      int x,
      int y,
      int uOffset,
      int vOffset,
      int uWidth,
      int vHeight,
      int textureWidth,
      int textureHeight
   ) {
      guiGraphics.blit(RenderPipelines.GUI_TEXTURED, resourceLocation, x, y, uOffset, vOffset, uWidth, vHeight, textureWidth, textureHeight);
   }

   public static void blitSprite(GuiGraphicsExtractor guiGraphics, Identifier resourceLocation, int x, int y, int width, int height) {
      guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, resourceLocation, x, y, width, height);
   }

}
