package com.yuushya.modelling.mixin;

import com.yuushya.modelling.gui.CenterColorSampler;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
   // After the level + post effects are in the main render target, before the
   // GUI (and its white crosshair) is drawn: the one deterministic point where
   // the center pixel is the finished scene color. See CenterColorSampler.
   @Inject(
      method = "render",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V")
   )
   private void yuushyaSampleCenterColor(CallbackInfo ci) {
      CenterColorSampler.sampleIfPicking();
   }
}
