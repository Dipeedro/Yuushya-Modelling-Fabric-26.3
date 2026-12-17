package com.yuushya.modelling.registries;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.block.blockstate.YuushyaBlockStates;
import com.yuushya.modelling.blockentity.itemblock.ItemBlock;
import com.yuushya.modelling.blockentity.showblock.ShowBlock;
import com.yuushya.modelling.blockentity.textblock.TextBlock;
import java.util.function.BiFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BlockRegistry {
   public static final Block SHOW_BLOCK = register("showblock", ShowBlock::new, 0);
   public static final Block ITEM_BLOCK = register("itemblock", ItemBlock::new, 1);
   public static final Block TEXT_BLOCK = register("textblock", TextBlock::new, 1);

   private static Block register(String name, BiFunction<Properties, Integer, Block> factory, int type) {
      ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Yuushya.yuushyaId(name));
      Properties properties = Properties.of()
         .setId(key)
         .noOcclusion()
         .dynamicShape()
         .forceSolidOn()
         .strength(4.0F)
         .lightLevel(blockState -> blockState.getValue(YuushyaBlockStates.LIT));
      return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties, type));
   }

   public static void register() {
   }
}
