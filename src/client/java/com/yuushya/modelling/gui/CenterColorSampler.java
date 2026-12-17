package com.yuushya.modelling.gui;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice.MappedView;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.yuushya.modelling.registries.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Samples the exact center pixel of the finished scene for the color picker.
 *
 * Why not glReadPixels in the HUD extract (the old approach)? In 26.3 the frame
 * is split into extract and render phases: GameRenderer.extract() runs the GUI/HUD
 * extract BEFORE GameRenderer.render() clears the main target and draws the level.
 * Reading the default framebuffer during extract therefore reads whatever the
 * previous frame left in the back buffer after present -- alternating scene/black,
 * which showed up as a flickering preview square and black saved colors. Reading
 * after the GUI is drawn instead samples the white crosshair (#FFFFFF).
 *
 * This sampler is called from a mixin right before GuiRenderer.render(), i.e.
 * after the level and post effects are in the main render target but before any
 * GUI (crosshair included) is drawn. It copies the center pixel of the main
 * target's color texture through the same command queue (copyTextureToBuffer,
 * like Screenshot), so ordering is deterministic. The copy is async: the HUD
 * only displays the last completed sample and the click reuses it, so preview,
 * stored color and clipboard always agree. On any failure the last valid color
 * is kept instead of flickering to black.
 */
public final class CenterColorSampler {
   // Last successfully sampled center color (0xRRGGBB), -1 if none yet.
   private static volatile int liveColor = -1;
   private static volatile boolean copyInFlight = false;

   private CenterColorSampler() {
   }

   public static int getLiveColor() {
      return liveColor;
   }

   /** Called on the render thread after the level render, before the GUI. */
   public static void sampleIfPicking() {
      Minecraft minecraft = Minecraft.getInstance();
      Player player = minecraft.player;
      if (player == null || minecraft.level == null || player.isSpectator()) {
         return;
      }
      if (!player.getMainHandItem().is(ItemRegistry.COLOR_PICKER_ITEM)) {
         return;
      }
      if (copyInFlight) {
         return;
      }
      RenderTarget target = minecraft.gameRenderer.mainRenderTarget();
      GpuTexture texture = target.getColorTexture();
      if (texture == null || texture.isClosed() || target.width <= 0 || target.height <= 0) {
         return;
      }
      int blockSize = texture.getFormat().blockSize();
      if (blockSize != 4) {
         // Unexpected format (e.g. a shaderpack changed the main target):
         // keep the last valid color rather than guessing a decode.
         return;
      }
      copyInFlight = true;
      try {
         GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "Yuushya color picker sample", 9, blockSize);
         RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToBuffer(
               texture,
               buffer,
               0L,
               () -> {
                  try {
                     MappedView read = buffer.map(true, false);
                     try {
                        int r = read.data().get(0) & 0xFF;
                        int g = read.data().get(1) & 0xFF;
                        int b = read.data().get(2) & 0xFF;
                        liveColor = r << 16 | g << 8 | b;
                     } finally {
                        read.close();
                     }
                  } catch (Throwable ignored) {
                     // Keep the last valid color; never flicker to black.
                  } finally {
                     buffer.close();
                     copyInFlight = false;
                  }
               },
               0,
               target.width / 2,
               target.height / 2,
               1,
               1
            );
      } catch (Throwable ignored) {
         copyInFlight = false;
      }
   }
}
