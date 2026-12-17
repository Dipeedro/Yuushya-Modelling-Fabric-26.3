package com.yuushya.modelling.registries;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntity;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntity;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntityRegistry {
   public static final BlockEntityType<ShowBlockEntity> SHOW_BLOCK_ENTITY = register("showblockentity", ShowBlockEntity::new, BlockRegistry.SHOW_BLOCK);
   public static final BlockEntityType<ItemBlockEntity> ITEM_BLOCK_ENTITY = register("itemblockentity", ItemBlockEntity::new, BlockRegistry.ITEM_BLOCK);
   public static final BlockEntityType<TextBlockEntity> TEXT_BLOCK_ENTITY = register("textblockentity", TextBlockEntity::new, BlockRegistry.TEXT_BLOCK);

   private static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType.BlockEntitySupplier<T> factory, Block block) {
      ResourceKey<BlockEntityType<?>> key = ResourceKey.create(Registries.BLOCK_ENTITY_TYPE, Yuushya.yuushyaId(name));
      // 26.3: construtor (supplier, Set<Block>); o boolean do 26.1 saiu
      return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, key, new BlockEntityType<>(factory, Set.of(block)));
   }

   public static void register() {
   }
}
