package com.yuushya.modelling.gui.widget;

import java.awt.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.CreateNarration;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;

public class ColorButton extends Button {
   public int color = Color.WHITE.getRGB();
   public boolean showEditor;

   public ColorButton(int x, int y, int width, int height, OnPress onPress, CreateNarration createNarration, int color) {
      super(x, y, width, height, Component.empty(), onPress, createNarration);
      this.color = color;
   }

   public ColorButton(int x, int y, int width, int height, OnPress onPress, CreateNarration createNarration) {
      super(x, y, width, height, Component.empty(), onPress, createNarration);
   }

   protected void extractContents(GuiGraphicsExtractor guiGraphicsExtractor, int i, int i1, float v) {
      if (this.showEditor) {
         guiGraphicsExtractor.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight(), Color.BLACK.getRGB());
      }

      guiGraphicsExtractor.fill(
         this.getX() + 2, this.getY() + 2, this.getX() + this.getWidth() - 2, this.getY() + this.getHeight() - 2, this.color | 0xFF000000
      );
   }
}
