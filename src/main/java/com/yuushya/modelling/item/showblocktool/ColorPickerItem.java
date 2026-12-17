package com.yuushya.modelling.item.showblocktool;

import com.yuushya.modelling.item.AbstractToolItem;
import com.yuushya.modelling.registries.DataComponentRegistry;
import com.yuushya.modelling.fabric.YuushyaClientHooks;
import java.awt.Color;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ColorPickerItem extends AbstractToolItem {
   public ColorPickerItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   @Override
   public InteractionResult inMainHandRightClickInAir(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (level.isClientSide()) {
         YuushyaClientHooks.pickColor(level, handItemStack);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (level.isClientSide()) {
         YuushyaClientHooks.pickColor(level, handItemStack);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public InteractionResult inMainHandLeftClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (level.isClientSide()) {
         Integer i = (Integer)handItemStack.get(DataComponentRegistry.COLOR_DATA);
         if (i != null) {
            YuushyaClientHooks.setClipboard(String.format("#%06X", i & 0xFFFFFF));
            return InteractionResult.SUCCESS;
         }
      }

      return InteractionResult.PASS;
   }

   @Override
   public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
      Integer i = (Integer)itemStack.get(DataComponentRegistry.COLOR_DATA);
      if (i != null) {
         String hex = String.format("#%06X", i & 0xFFFFFF);
         builder.accept(Component.literal(hex).withColor(i));
      } else {
         builder.accept(Component.translatable("item.yuushya.color_picker.none").withColor(Color.LIGHT_GRAY.getRGB()));
      }

      super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
   }
}
