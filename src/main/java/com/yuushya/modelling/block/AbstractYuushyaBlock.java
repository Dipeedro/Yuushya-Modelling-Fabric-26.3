package com.yuushya.modelling.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class AbstractYuushyaBlock extends Block {
   private final Integer tipLines;

   public AbstractYuushyaBlock(Properties properties, Integer tipLines) {
      super(properties);
      this.tipLines = tipLines;
   }
}
