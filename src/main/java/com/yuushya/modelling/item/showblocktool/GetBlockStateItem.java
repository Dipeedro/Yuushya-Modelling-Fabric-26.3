package com.yuushya.modelling.item.showblocktool;

import com.yuushya.modelling.blockentity.showblock.ShowBlock;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntity;
import com.yuushya.modelling.item.AbstractToolItem;
import com.yuushya.modelling.registries.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class GetBlockStateItem extends AbstractToolItem {
   private BlockState blockState = Blocks.AIR.defaultBlockState();

   public GetBlockStateItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   @Override
   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      this.getTag(handItemStack);
      if (blockStateTarget.getBlock() instanceof ShowBlock) {
         ShowBlockEntity showBlockEntity = (ShowBlockEntity)level.getBlockEntity(blockPos);
         BlockState blockStateShowBlock = showBlockEntity.getTransFormDataNow().blockState;
         if (blockStateShowBlock.getBlock() instanceof AirBlock) {
            player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".mainhand.pass"));
            return InteractionResult.PASS;
         }

         blockStateTarget = blockStateShowBlock;
         showBlockEntity.removeTransFormDataNow();
         showBlockEntity.saveChanged();
      }

      this.blockState = blockStateTarget;
      this.setTag(handItemStack);
      player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".mainhand.success"));
      return InteractionResult.SUCCESS;
   }

   @Override
   public InteractionResult inOffHandRightClickOnBlock(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      this.getTag(handItemStack);
      if (this.blockState.getBlock() instanceof AirBlock) {
         player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".offhand.fail"));
         return InteractionResult.SUCCESS;
      } else if (blockStateTarget.getBlock() instanceof ShowBlock) {
         ShowBlockEntity showBlockEntity = (ShowBlockEntity)level.getBlockEntity(blockPos);
         showBlockEntity.setSlotBlockStateNow(this.blockState);
         showBlockEntity.setSlotShown(showBlockEntity.getSlot(), true);
         showBlockEntity.saveChanged();
         player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".offhand.success"));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public void getTag(ItemStack itemStack) {
      this.blockState = (BlockState)itemStack.getOrDefault((DataComponentType)DataComponentRegistry.BLOCKSTATE, Blocks.AIR.defaultBlockState());
   }

   public void setTag(ItemStack itemStack) {
      itemStack.set((DataComponentType)DataComponentRegistry.BLOCKSTATE, this.blockState);
   }
}
