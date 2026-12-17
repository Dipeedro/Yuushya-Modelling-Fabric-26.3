package com.yuushya.modelling.client.anvilcraft.rendering;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public class ChunkEventListener {
   public static void register() {
      ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> onChunkLoad(chunk));
      ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> onChunkUnload(chunk));
   }

   public static void onChunkLoad(LevelChunk chunk) {
      CachedBERenderingPipeline pipeline = CachedBERenderingPipeline.getInstance();
      if (pipeline != null) {
         for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (CachedModeClient.INSTANCE.isCachedModeEnabledOn(blockEntity)) {
               pipeline.getRenderRegion(ChunkPos.containing(blockEntity.getBlockPos())).addIfPossible(blockEntity);
            }
         }
      }
   }

   public static void onChunkUnload(LevelChunk chunk) {
      CachedBERenderingPipeline pipeline = CachedBERenderingPipeline.getInstance();
      if (pipeline != null) {
         for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            if (CachedModeClient.INSTANCE.isCachedModeEnabledOn(blockEntity)) {
               pipeline.getRenderRegion(ChunkPos.containing(blockEntity.getBlockPos())).blockRemoved(blockEntity);
            }
         }
      }
   }
}
