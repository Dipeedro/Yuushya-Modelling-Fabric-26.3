package com.yuushya.modelling.item.showblocktool;

import com.yuushya.modelling.blockentity.showblock.ShowBlock;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntity;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.item.AbstractToolItem;
import com.yuushya.modelling.registries.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;

public class MoveTransformDataItem extends AbstractToolItem {
   private final TransformBlockData transformData = new TransformBlockData();

   public MoveTransformDataItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   @Override
   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      this.getTag(level, handItemStack);
      if (blockStateTarget.getBlock() instanceof ShowBlock) {
         ShowBlockEntity showBlockEntity = (ShowBlockEntity)level.getBlockEntity(blockPos);
         BlockState blockStateShowBlock = showBlockEntity.getTransFormDataNow().blockState;
         if (blockStateShowBlock.getBlock() instanceof AirBlock) {
            player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".mainhand.pass"));
            return InteractionResult.PASS;
         }

         this.transformData.set(showBlockEntity.getTransFormDataNow());
         showBlockEntity.removeTransFormDataNow();
         showBlockEntity.saveChanged();
      } else {
         this.transformData.set();
         this.transformData.blockState = blockStateTarget;
      }

      this.setTag(handItemStack, level.registryAccess());
      player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".mainhand.success"));
      return InteractionResult.SUCCESS;
   }

   @Override
   public InteractionResult inOffHandRightClickOnBlock(Player player, BlockState blockStateTarget, Level level, BlockPos blockPos, ItemStack handItemStack) {
      this.getTag(level, handItemStack);
      if (this.transformData.blockState.getBlock() instanceof AirBlock) {
         player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".offhand.fail"));
         return InteractionResult.SUCCESS;
      } else if (blockStateTarget.getBlock() instanceof ShowBlock) {
         ShowBlockEntity showBlockEntity = (ShowBlockEntity)level.getBlockEntity(blockPos);
         showBlockEntity.getTransFormDataNow().set(this.transformData);
         showBlockEntity.saveChanged();
         player.sendOverlayMessage(Component.translatable(this.getDescriptionId() + ".offhand.success"));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public void getTag(Level level, ItemStack itemStack) {
      CustomData customData = (CustomData)itemStack.getOrDefault(DataComponentRegistry.TRANSFORM_DATA, CustomData.EMPTY);
      CompoundTag compoundTag = customData.copyTag();
      if (compoundTag.contains("TransformData")) {
         this.transformData.load(compoundTag.getCompound("TransformData").orElse(new CompoundTag()));
      } else {
         customData = (CustomData)itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         compoundTag = customData.copyTag();
         if (compoundTag.contains("TransformData")) {
            this.transformData.load(compoundTag.getCompound("TransformData").orElse(new CompoundTag()));
         }
      }
   }

   public void setTag(ItemStack itemStack, Provider registries) {
      CompoundTag transformDataTag = new CompoundTag();
      this.transformData.saveAdditional(transformDataTag, registries);
      CompoundTag compoundTag = new CompoundTag();
      compoundTag.put("TransformData", transformDataTag);
      itemStack.set(DataComponentRegistry.TRANSFORM_DATA, CustomData.of(compoundTag));
   }
}
