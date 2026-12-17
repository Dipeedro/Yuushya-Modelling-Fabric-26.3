package com.yuushya.modelling.mixin;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.yuushya.modelling.client.anvilcraft.rendering.CachedBERenderingPipeline;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fase 5.0.4: captura o RenderPass principal do nivel para o desenho
 * cacheado desenhar NELE, em vez de abrir passe proprio.
 *
 * Por que: os eventos Fabric AFTER_SOLID_FEATURES/AFTER_TRANSLUCENT_FEATURES
 * disparam dentro do passe principal (executeSolid/executeClassicTransparency,
 * que recebem o passe como parametro), e o renderpearl proibe tanto
 * writeToBuffer quanto createRenderPass com um passe aberto
 * (IllegalStateException "Close the existing render pass..."). O contexto
 * do Fabric nao expoe o passe, entao ele e capturado aqui: HEAD guarda,
 * RETURN limpa (so se for o mesmo). Assinaturas conferidas no jar 26.3;
 * no pack do Pedro os eventos disparam nesses metodos (log fase5.0.3).
 * Com OIT ligado, AFTER_TRANSLUCENT_FEATURES dispara no RETURN de
 * executeOit, fora de passe: ai currentPass e null e o pipeline abre
 * passe proprio no main target (legal nesse ponto).
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
   @Inject(
      method = "executeSolid(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
      at = @At("HEAD")
   )
   private void yuushyaCaptureSolidPass(
      ChunkSectionsToRender sections, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, CallbackInfo ci
   ) {
      CachedBERenderingPipeline.setCurrentPass(pass);
   }

   @Inject(
      method = "executeSolid(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
      at = @At("RETURN")
   )
   private void yuushyaClearSolidPass(
      ChunkSectionsToRender sections, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, CallbackInfo ci
   ) {
      CachedBERenderingPipeline.clearCurrentPass(pass);
   }

   @Inject(
      method = "executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
      at = @At("HEAD")
   )
   private void yuushyaCaptureTranslucentPass(
      ChunkSectionsToRender sections, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, CallbackInfo ci
   ) {
      CachedBERenderingPipeline.setCurrentPass(pass);
   }

   @Inject(
      method = "executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
      at = @At("RETURN")
   )
   private void yuushyaClearTranslucentPass(
      ChunkSectionsToRender sections, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, CallbackInfo ci
   ) {
      CachedBERenderingPipeline.clearCurrentPass(pass);
   }
}
