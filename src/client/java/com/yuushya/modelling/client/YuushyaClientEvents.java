package com.yuushya.modelling.client;

import com.yuushya.modelling.client.anvilcraft.rendering.CachedBERenderingPipeline;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/**
 * Fase 5: ligacao Fabric do pipeline cacheado. No NeoForge era
 * RenderFrameEvent.Pre (runTasks) + RenderLevelStageEvent
 * AfterOpaqueBlocks/AfterTranslucentFeatures (render). Equivalente 26.3:
 * LevelRenderEvents.AFTER_SOLID_FEATURES / AFTER_TRANSLUCENT_FEATURES para
 * desenhar (drawFromBuffer puro no passe principal capturado pelo
 * LevelRendererMixin), LevelRenderEvents.BEFORE_RENDER_PASS para preparar
 * tudo que escreve buffer/uniform ou cria recurso fora do passe
 * (fase5.0.4: Lighting.updateLevel, RenderType.prepare, indice sequencial,
 * compilacao de pipeline) e ClientTickEvents.END_CLIENT_TICK para
 * reconstruir regioes sujas (fase5.0.3: upload de buffer dentro do passe
 * principal do nivel lanca IllegalStateException no renderpearl; o fim do
 * tick roda na render thread fora de qualquer passe). Com o cache
 * desligado (default), getInstance() e null e nada acontece.
 */
public class YuushyaClientEvents {
   public static void register() {
      LevelRenderEvents.BEFORE_RENDER_PASS.register(context -> onBeforeRenderPass());
      LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> onAfterOpaqueBlocks());
      LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(context -> onAfterTranslucentFeatures());
      ClientTickEvents.END_CLIENT_TICK.register(client -> onEndClientTick());
   }

   public static void onBeforeRenderPass() {
      if (CachedBERenderingPipeline.getInstance() != null) {
         CachedBERenderingPipeline.getInstance().prepareFrame();
      }
   }

   public static void onEndClientTick() {
      if (CachedBERenderingPipeline.getInstance() != null) {
         CachedBERenderingPipeline.getInstance().rebuildDirtyRegions();
      }
   }

   public static void onFramePre() {
      if (CachedBERenderingPipeline.getInstance() != null) {
         CachedBERenderingPipeline.getInstance().runTasks();
      }
   }

   public static void onAfterOpaqueBlocks() {
      if (CachedBERenderingPipeline.getInstance() != null) {
         CachedBERenderingPipeline.getInstance().render(false);
      }
   }

   public static void onAfterTranslucentFeatures() {
      if (CachedBERenderingPipeline.getInstance() != null) {
         CachedBERenderingPipeline.getInstance().render(true);
      }
   }
}
