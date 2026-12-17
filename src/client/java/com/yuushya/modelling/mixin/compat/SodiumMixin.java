package com.yuushya.modelling.mixin.compat;

import com.yuushya.modelling.client.anvilcraft.rendering.CachedBERenderingPipeline;
import com.yuushya.modelling.client.anvilcraft.rendering.CachedModeClient;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.SortedSet;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fase 5: suprimir o extract do BER para itemblock em modo cacheado,
 * ja que com Sodium quem extrai BEs e o SodiumWorldRenderer, nao o
 * LevelRenderer. Escrito sem referenciar classes do Sodium (target por
 * string + @Pseudo): nenhum jar do Sodium esta no cache de build.
 *
 * fase5.0.2: a versao anterior usava @WrapOperation no INVOKE de
 * tryExtractRenderState dentro de extractBlockEntity — o mesmo ponto
 * que o BetterBlockEntities envolve no pack do Pedro. Depois que o BBE
 * mescla, a chamada alvo some e o mixin inteiro falha ao aplicar
 * (InvalidInjectionException no log dele, 2026-12-17), entao a
 * supressao nunca era confirmada e o cache nunca ativava. Agora a
 * injecao e no HEAD do proprio extractBlockEntity (void, confirmado
 * pelo descritor no log: extractBlockEntity(...)V), cancellable:
 * BE suprimido cancela o metodo inteiro antes de qualquer wrap
 * interno rodar; BE nao suprimido segue o fluxo normal, com BBE e
 * tudo. Funciona com e sem BBE, e nao depende de chamada interna
 * nenhuma. Config separada required=false/defaultRequire=0 + plugin:
 * se a assinatura mudar, nao aplica e o pipeline nao ativa com Sodium
 * presente (BER comum desenha, sem desenho duplo nem invisivel).
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer", priority = 1100)
public class SodiumMixin {
   @Inject(
      method = "extractBlockEntity(Lnet/minecraft/world/level/block/entity/BlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/Camera;FLit/unimi/dsi/fastutil/longs/Long2ObjectMap;Lnet/minecraft/client/renderer/state/level/LevelRenderState;Z)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void yuushya$suppressCachedBlockEntity(
      BlockEntity blockEntity,
      com.mojang.blaze3d.vertex.PoseStack poseStack,
      Camera camera,
      float partialTicks,
      Long2ObjectMap<SortedSet<BlockDestructionProgress>> progression,
      LevelRenderState levelRenderState,
      boolean globallyRendered,
      CallbackInfo ci
   ) {
      CachedBERenderingPipeline.sodiumSuppressionConfirmed = true;
      CachedBERenderingPipeline pipeline = CachedBERenderingPipeline.getInstance();
      if (pipeline != null
         && CachedModeClient.INSTANCE.isCachedModeEnabledOn(blockEntity)
         && pipeline.trySuppress(blockEntity)) {
         ci.cancel();
      }
   }

   @Inject(method = "extractBlockEntities", at = @At("TAIL"))
   public void submitTask(
      Camera camera, float tickDelta, Long2ObjectMap<SortedSet<BlockDestructionProgress>> progression, LevelRenderState levelRenderState, CallbackInfo ci
   ) {
      CachedBERenderingPipeline.sodiumSuppressionConfirmed = true;
      CachedBERenderingPipeline pipeline = CachedBERenderingPipeline.getInstance();
      if (pipeline != null) {
         pipeline.runTasks();
      }
   }
}
