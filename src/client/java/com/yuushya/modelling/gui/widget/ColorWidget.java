package com.yuushya.modelling.gui.widget;

import com.yuushya.modelling.utils.YuushyaBlit;
import java.awt.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.NotNull;

public class ColorWidget extends AbstractWidget {
   private final AbstractColorScreen colorScreen;
   private final Identifier HUE_TEXTURE = Identifier.fromNamespaceAndPath("yuushya", "textures/gui/hue_texture.png");
   private final Identifier WHITE_TEXTURE = Identifier.fromNamespaceAndPath("yuushya", "textures/gui/white_texture.png");
   private final Identifier BLACK_TEXTURE = Identifier.fromNamespaceAndPath("yuushya", "textures/gui/black_texture.png");
   private final int WIDTH = 75;
   private final int xPadding = 5;
   private final int yPadding = 5;
   private final int yHeight = 65;
   float[] hsbVals = new float[3];

   public ColorWidget(int posX, int posY, int width, int height, int finalColor, Component message, AbstractColorScreen colorScreen) {
      super(posX, posY, width, height, message);
      this.colorScreen = colorScreen;
      Color color = new Color(finalColor);
      Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), this.hsbVals);
   }

   protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float tick) {
      String hsv = String.format("H: %.2f S: %.2f V: %.2f", this.hsbVals[0], this.hsbVals[1], this.hsbVals[2]);
      guiGraphics.fill(this.getX() - 1, this.getY() - 1, this.getX() + this.getWidth() + 1, this.getY() + this.getHeight() + 26, ARGB.color(72, 0, 0, 0));
      guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.getWidth(), this.getY() + this.getHeight() + 25, ARGB.color(72, 0, 0, 0));
      guiGraphics.text(this.colorScreen.getColorFont(), hsv, this.getX() + 5, this.getY() + 145, ARGB.color(255, 255, 255, 255), false);
      YuushyaBlit.blit(guiGraphics, this.HUE_TEXTURE, this.getX() + 5, this.getY() + 35, 0, 0, 75, 10, 75, 10);
      guiGraphics.fill(this.getX() + 5 - 1, this.getY() + 65 - 1, this.getX() + 5 + 75 + 1, this.getY() + 65 + 75 + 1, ARGB.color(72, 255, 255, 255));
      guiGraphics.fill(this.getX() + 5, this.getY() + 65, this.getX() + 5 + 75, this.getY() + 65 + 75, Color.HSBtoRGB(this.hsbVals[0], 1.0F, 1.0F));
      YuushyaBlit.blit(guiGraphics, this.WHITE_TEXTURE, this.getX() + 5, this.getY() + 65, 0, 0, 75, 75, 75, 75);
      YuushyaBlit.blit(guiGraphics, this.BLACK_TEXTURE, this.getX() + 5, this.getY() + 65, 0, 0, 75, 75, 75, 75);
      int hueX = (int)(this.getX() + 5 + this.hsbVals[0] * 75.0F);
      int hueY = this.getY() + 35;
      this.drawArrow(guiGraphics, hueX, hueY);
      int satX = (int)(this.getX() + 5 + this.hsbVals[1] * 75.0F);
      int valY = (int)(this.getY() + 65 + (1.0F - this.hsbVals[2]) * 75.0F);
      this.drawCross(guiGraphics, satX, valY);
   }

   private void drawCross(GuiGraphicsExtractor guiGraphics, int x, int y) {
      guiGraphics.horizontalLine(x - 2, x + 2, y, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x, y - 3, y + 3, ARGB.color(255, 0, 0, 0));
   }

   private void drawArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
      guiGraphics.verticalLine(x, y - 4, y + 4, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x - 1, y - 4, y + 3, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x + 1, y - 4, y + 3, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x - 2, y - 4, y + 2, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x + 2, y - 4, y + 2, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x - 3, y - 4, y + 1, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x + 3, y - 4, y + 1, ARGB.color(255, 0, 0, 0));
      guiGraphics.verticalLine(x, y - 3, y + 3, ARGB.color(255, 255, 255, 255));
      guiGraphics.verticalLine(x - 1, y - 3, y + 2, ARGB.color(255, 255, 255, 255));
      guiGraphics.verticalLine(x + 1, y - 3, y + 2, ARGB.color(255, 255, 255, 255));
      guiGraphics.verticalLine(x - 2, y - 3, y + 1, ARGB.color(255, 255, 255, 255));
      guiGraphics.verticalLine(x + 2, y - 3, y + 1, ARGB.color(255, 255, 255, 255));
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      this.colorScreen.setColorFocused(this);
      this.colorScreen.setColorDragging(true);
      this.changeColor(event.x(), event.y());
      return super.mouseClicked(event, doubleClick);
   }

   protected void onDrag(MouseButtonEvent event, double dragX, double dragY) {
      super.onDrag(event, dragX, dragY);
      this.changeColor(event.x(), event.y());
   }

   private void changeColor(double mouseX, double mouseY) {
      if (this.visible) {
         mouseX -= this.getX();
         mouseY -= this.getY();
         int MARGIN = 4;
         if (mouseY >= 35.0 && mouseY <= 45.0 && mouseX >= 1.0 && mouseX <= 84.0) {
            double clampedX = Math.clamp(mouseX, 5.0, 80.0);
            float hue = (float)((clampedX - 5.0) / 75.0);
            this.hsbVals[0] = hue;
            this.updateData();
            this.setEditBox();
         }

         if (mouseY >= 61.0 && mouseY <= 144.0 && mouseX >= 1.0 && mouseX <= 84.0) {
            double clampedX = Math.clamp(mouseX, 5.0, 80.0);
            double clampedY = Math.clamp(mouseY, 65.0, 140.0);
            float brightness = 1.0F - (float)((clampedY - 65.0) / 75.0);
            float saturation = (float)((clampedX - 5.0) / 75.0);
            this.hsbVals[1] = saturation;
            this.hsbVals[2] = brightness;
            this.updateData();
            this.setEditBox();
         }
      }
   }

   private void setEditBox() {
      int rgb = Color.getHSBColor(this.hsbVals[0], this.hsbVals[1], this.hsbVals[2]).getRGB();
      String hex = String.format("#%06X", 16777215 & rgb);
      this.colorScreen.getColorEditBox().setValue(hex);
   }

   private void updateData() {
      this.colorScreen.updateColorData(Color.HSBtoRGB(this.hsbVals[0], this.hsbVals[1], this.hsbVals[2]));
   }

   public int getColor() {
      return Color.HSBtoRGB(this.hsbVals[0], this.hsbVals[1], this.hsbVals[2]);
   }

   public void setColor(int color) {
      Color c = new Color(color);
      Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), this.hsbVals);
   }

   protected void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {
   }
}
