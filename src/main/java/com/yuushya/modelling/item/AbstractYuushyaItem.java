package com.yuushya.modelling.item;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;

public class AbstractYuushyaItem extends Item {
   private final Integer tipLines;

   public AbstractYuushyaItem(Properties properties, Integer tipLines) {
      super(properties);
      this.tipLines = tipLines;
   }

   public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
      for (int i = 1; i <= this.tipLines; i++) {
         builder.accept(Component.translatable(this.getDescriptionId() + ".line" + i));
      }
   }
}
