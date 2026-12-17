package com.yuushya.modelling.gui.widget;

import com.mojang.blaze3d.platform.NativeImage;
import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.utils.ShareUtils;
import java.awt.Color;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

public class ColorTexture implements AutoCloseable {
   private static Identifier HueTextureLocation = Yuushya.id("hue");
   private static Identifier WhiteTextureLocation = Yuushya.id("white");
   private static Identifier BlackTextureLocation = Yuushya.id("black");
   private final DynamicTexture HueTexture = new DynamicTexture("hue_texture", 256, 1, false);
   private final DynamicTexture WhiteTexture = new DynamicTexture("white_texture", 256, 1, false);
   private final DynamicTexture BlackTexture = new DynamicTexture("black_texture", 1, 256, false);

   public ColorTexture() {
      Minecraft.getInstance().getTextureManager().register(getHueTextureLocation(), this.HueTexture);
      Minecraft.getInstance().getTextureManager().register(getWhiteTextureLocation(), this.WhiteTexture);
      Minecraft.getInstance().getTextureManager().register(getBlackTextureLocation(), this.BlackTexture);
      NativeImage lightPixels = this.HueTexture.getPixels();
      NativeImage whitePixels = this.WhiteTexture.getPixels();
      NativeImage blackPixels = this.BlackTexture.getPixels();

      for (int x = 0; x < 256; x++) {
         float hue = x / 256.0F;
         int rgba = Color.HSBtoRGB(hue, 1.0F, 1.0F);
         int abgr = ShareUtils.getABGR(rgba);

         for (int y = 0; y < 1; y++) {
            lightPixels.setPixelABGR(x, y, abgr);
         }
      }

      for (int x = 0; x < 256; x++) {
         int alpha = 255 - x * 255 / 255;
         int r = 255;
         int g = 255;
         int b = 255;
         int rgba = alpha << 24 | r << 16 | g << 8 | b;
         int abgr = ShareUtils.getABGR(rgba);

         for (int y = 0; y < 1; y++) {
            whitePixels.setPixelABGR(x, y, abgr);
         }
      }

      for (int x = 0; x < 256; x++) {
         int alpha = x * 255 / 255;
         int r = 0;
         int g = 0;
         int b = 0;
         int rgba = alpha << 24 | r << 16 | g << 8 | b;
         int abgr = ShareUtils.getABGR(rgba);

         for (int y = 0; y < 1; y++) {
            blackPixels.setPixelABGR(y, x, abgr);
         }
      }

      this.HueTexture.upload();
      this.WhiteTexture.upload();
      this.BlackTexture.upload();
   }

   @Override
   public void close() {
      this.HueTexture.close();
      this.WhiteTexture.close();
      this.BlackTexture.close();
   }

   @Generated
   public static Identifier getHueTextureLocation() {
      return HueTextureLocation;
   }

   @Generated
   public static Identifier getWhiteTextureLocation() {
      return WhiteTextureLocation;
   }

   @Generated
   public static Identifier getBlackTextureLocation() {
      return BlackTextureLocation;
   }
}
