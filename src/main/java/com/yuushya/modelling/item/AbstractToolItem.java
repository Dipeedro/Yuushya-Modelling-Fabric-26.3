package com.yuushya.modelling.item;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class AbstractToolItem extends AbstractYuushyaItem {
   public AbstractToolItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   public float getDestroySpeed(ItemStack stack, BlockState state) {
      return 119.5F;
   }

   public boolean canDestroyBlock(ItemStack itemStack, BlockState blockState, Level level, BlockPos blockPos, LivingEntity livingEntity) {
      if (livingEntity instanceof Player player) {
         InteractionResult result = this.inMainHandLeftClickOnBlock(player, blockState, level, blockPos, player.getItemInHand(InteractionHand.MAIN_HAND));
         if (!level.isClientSide() && result.consumesAction()) {
            level.playSound(null, blockPos, (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 1.0F, 0.2F);
         }

         return true;
      } else {
         return false;
      }
   }

   public InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
      BlockPos blockPos = player.blockPosition();
      ItemStack handItemStack = player.getItemInHand(hand);
      InteractionResult resultHolder;
      if (hand == InteractionHand.OFF_HAND) {
         resultHolder = this.inOffHandRightClickInAir(player, level.getBlockState(blockPos), level, blockPos, handItemStack);
      } else {
         resultHolder = this.inMainHandRightClickInAir(player, level.getBlockState(blockPos), level, blockPos, handItemStack);
      }

      if (!level.isClientSide() && resultHolder.consumesAction()) {
         level.playSound(null, blockPos, (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 1.0F, 0.2F);
      }

      return resultHolder;
   }

   public InteractionResult useOn(UseOnContext useOnContext) {
      Player player = useOnContext.getPlayer();
      Level level = useOnContext.getLevel();
      InteractionHand hand = useOnContext.getHand();
      BlockPos blockPos = useOnContext.getClickedPos();
      InteractionResult result;
      if (hand == InteractionHand.OFF_HAND) {
         result = this.inOffHandRightClickOnBlock(player, level.getBlockState(blockPos), level, blockPos, useOnContext.getItemInHand());
      } else {
         result = this.inMainHandRightClickOnBlock(player, level.getBlockState(blockPos), level, blockPos, useOnContext.getItemInHand());
      }

      if (!level.isClientSide() && result.consumesAction()) {
         level.playSound(null, blockPos, (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 1.0F, 0.2F);
      }

      return result;
   }

   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      return InteractionResult.PASS;
   }

   public InteractionResult inMainHandLeftClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      return InteractionResult.PASS;
   }

   public InteractionResult inOffHandRightClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      return InteractionResult.PASS;
   }

   public InteractionResult inMainHandRightClickInAir(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      return InteractionResult.PASS;
   }

   public InteractionResult inOffHandRightClickInAir(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      return InteractionResult.PASS;
   }
}
