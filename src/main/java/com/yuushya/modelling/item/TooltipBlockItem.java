package com.yuushya.modelling.item;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class TooltipBlockItem extends BlockItem {
   int tipLines;

   public TooltipBlockItem(Block block, Properties properties, int tipLines) {
      super(block, properties);
      this.tipLines = tipLines;
   }

   public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
      for (int i = 1; i <= this.tipLines; i++) {
         builder.accept(Component.translatable(this.getDescriptionId() + ".line" + i));
      }
   }
}
