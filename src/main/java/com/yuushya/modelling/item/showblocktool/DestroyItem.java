package com.yuushya.modelling.item.showblocktool;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntity;
import com.yuushya.modelling.blockentity.transformData.ITransformDataInventory;
import com.yuushya.modelling.blockentity.transformData.ITransformDataProvider;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.item.AbstractMultiPurposeToolItem;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.utils.DeprecatedMethod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.util.ProblemReporter.IndexedPathElement;
import net.minecraft.util.ProblemReporter.ScopedCollector;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;

public class DestroyItem extends AbstractMultiPurposeToolItem {
   public DestroyItem(Properties properties, Integer tipLines) {
      super(properties, tipLines);
   }

   public static void saveToItem(ItemStack itemStack, BlockState blockState, Provider registries) {
      List<ITransformDataProvider> transformDataList = new ArrayList<>();
      TransformBlockData data = new TransformBlockData();
      data.blockState = blockState;
      data.isShown = true;
      transformDataList.add(data);
      saveToItem(itemStack, transformDataList, registries);
   }

   public static void saveToItem(ItemStack itemStack, List<? extends ITransformDataProvider> transformDataList, Provider registries) {
      ScopedCollector reporter = new ScopedCollector(new IndexedPathElement(1), Yuushya.SLF_LOGGER);

      try {
         TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
         ITransformDataInventory.saveAdditional(output, transformDataList, registries);
         BlockItem.setBlockEntityData(itemStack, BlockEntityRegistry.SHOW_BLOCK_ENTITY, output);
      } catch (Throwable var7) {
         try {
            reporter.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      reporter.close();
   }

   @Override
   public InteractionResult inMainHandRightClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      ItemStack offhandItem = player.getOffhandItem();
      if (offhandItem.getItem() instanceof BlockItem blockItem) {
         if (!(blockItem.getBlock() instanceof AbstractTransformBlock)) {
            return InteractionResult.PASS;
         } else {
            if (blockState.getBlock() instanceof AbstractTransformBlock) {
               if (level.getBlockEntity(blockPos) instanceof AbstractTransformBlockEntity showBlockEntity) {
                  DeprecatedMethod.saveToItem(showBlockEntity, offhandItem, level.registryAccess());
                  showBlockEntity.writeBlockState(offhandItem, blockState);
               }
            } else {
               saveToItem(offhandItem, blockState, level.registryAccess());
            }

            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public InteractionResult inMainHandLeftClickOnBlock(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (blockState.getBlock() instanceof AbstractTransformBlock showBlock
         && level.getBlockEntity(blockPos) instanceof AbstractTransformBlockEntity showBlockEntity
         && !level.isClientSide()) {
         ItemStack itemStack = new ItemStack(showBlock);
         DeprecatedMethod.saveToItem(showBlockEntity, itemStack, level.registryAccess());
         showBlockEntity.writeBlockState(itemStack, blockState);
         level.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 35);
         level.levelEvent(player, 2001, blockPos, Block.getId(blockState));
         if (!player.isCreative()) {
            handItemStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
         }

         ItemEntity itemEntity = new ItemEntity(level, blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack);
         itemEntity.setDefaultPickUpDelay();
         level.addFreshEntity(itemEntity);
      }

      return InteractionResult.SUCCESS;
   }
}
