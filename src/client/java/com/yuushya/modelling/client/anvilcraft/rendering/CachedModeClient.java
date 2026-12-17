package com.yuushya.modelling.client.anvilcraft.rendering;

import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CachedModeClient {
   public static final CachedModeClient INSTANCE = new CachedModeClient();
   public final Set<ChunkPos> safeSet = ConcurrentHashMap.newKeySet();

   /**
    * Modo cacheado do BE (toggle estrela desligado), como no original.
    * So vira supressao de BER se o pipeline estiver ativo e o BE ja estiver
    * no mesh — ver CachedBERenderingPipeline.trySuppress. Com o cache
    * desligado (default fase 5.0), isto nao suprime nada.
    */
   public boolean isCachedModeEnabledOn(BlockEntity be) {
      return be instanceof ItemBlockEntity itemBlockEntity
         ? !(Boolean)itemBlockEntity.getBlockState().getValue(AbstractTransformBlock.ENABLE_SPECIAL_RENDER)
         : false;
   }
}
