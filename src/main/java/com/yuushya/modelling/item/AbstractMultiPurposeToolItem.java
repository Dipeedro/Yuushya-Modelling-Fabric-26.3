package com.yuushya.modelling.item;

import com.yuushya.modelling.registries.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AbstractMultiPurposeToolItem extends AbstractToolItem {
   protected int MAX_FORMS;
   private int _form_now = 0;

   public AbstractMultiPurposeToolItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   public int getForm() {
      return this._form_now;
   }

   public void changeForm() {
      if (++this._form_now >= this.MAX_FORMS) {
         this._form_now = 0;
      }
   }

   public void getTag(ItemStack itemStack) {
      this._form_now = (Integer)itemStack.getOrDefault(DataComponentRegistry.TRANS_DIRECTION, 0);
   }

   public void setTag(ItemStack itemStack) {
      itemStack.set(DataComponentRegistry.TRANS_DIRECTION, this._form_now);
   }

   @Override
   public InteractionResult inOffHandRightClickInAir(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (this.MAX_FORMS <= 1) {
         // No modes to cycle (history/engrave/destroy/shape/scale): don't show a raw ".0" key.
         return InteractionResult.PASS;
      }

      this.getTag(handItemStack);
      this.changeForm();
      this.setTag(handItemStack);
      player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + "." + this._form_now));
      return InteractionResult.PASS;
   }
}
