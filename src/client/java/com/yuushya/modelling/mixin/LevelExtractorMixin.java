package com.yuushya.modelling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.client.anvilcraft.rendering.CachedBERenderingPipeline;
import com.yuushya.modelling.client.anvilcraft.rendering.CachedModeClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fase 5, dois papeis no LevelExtractor 26.3 (o extract saiu do
 * LevelRenderer; tryExtractRenderState perdeu o Frustum e ganhou boolean):
 *
 * 1. Supressao do BER para itemblock ja presente no mesh cacheado
 *    (equivalente ao LevelRendererMixin do original). So suprime se o
 *    pipeline estiver ativo e o BE estiver meshed — ver trySuppress.
 *    Com Sodium, quem extrai e o SodiumWorldRenderer (SodiumMixin).
 * 2. RenderInsideEvent: camera dentro de bloco do mod nao tampa a tela.
 *    No NeoForge cancelava-se o RenderBlockScreenEffectEvent; na 26.3 o
 *    overlay nasce de getViewBlockingState -> PlayerRenderState.blockOverlay.
 */
@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
   @WrapOperation(
      method = "extractVisibleBlockEntities(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/state/level/LevelRenderState;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderDispatcher;tryExtractRenderState(Lnet/minecraft/world/level/block/entity/BlockEntity;FLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;Z)Lnet/minecraft/client/renderer/blockentity/state/BlockEntityRenderState;"
      )
   )
   <E extends BlockEntity, S extends BlockEntityRenderState> S wrapRenderBlockEntity(
      BlockEntityRenderDispatcher instance,
      E blockEntity,
      float partialTicks,
      @Nullable CrumblingOverlay breakProgress,
      boolean globallyRendered,
      Operation<S> original
   ) {
      CachedBERenderingPipeline pipeline = CachedBERenderingPipeline.getInstance();
      if (pipeline != null
         && CachedModeClient.INSTANCE.isCachedModeEnabledOn(blockEntity)
         && pipeline.trySuppress(blockEntity)) {
         return null;
      }
      return original.call(instance, blockEntity, partialTicks, breakProgress, globallyRendered);
   }

   @Inject(
      method = "extractVisibleBlockEntities(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/state/level/LevelRenderState;)V",
      at = @At("TAIL")
   )
   public void submitTask(Camera camera, float deltaPartialTick, LevelRenderState levelRenderState, CallbackInfo ci) {
      CachedBERenderingPipeline pipeline = CachedBERenderingPipeline.getInstance();
      if (pipeline != null) {
         pipeline.runTasks();
      }
   }

   @Inject(method = "getViewBlockingState", at = @At("RETURN"), cancellable = true)
   private static void yuushyaNoOverlayInsideModBlock(CallbackInfoReturnable<@Nullable BlockState> cir) {
      BlockState state = cir.getReturnValue();
      if (state != null && state.getBlock() instanceof AbstractTransformBlock) {
         cir.setReturnValue(null);
      }
   }
}
