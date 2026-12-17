package com.yuushya.modelling.blockentity.itemblock;

import com.yuushya.modelling.block.blockstate.YuushyaBlockStates;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntity;
import com.yuushya.modelling.blockentity.BlockShape;
import com.yuushya.modelling.blockentity.transformData.ITransformItemDataInventory;
import com.yuushya.modelling.blockentity.transformData.TransformItemData;
import com.yuushya.modelling.gui.engrave.EngraveItemResult;
import com.yuushya.modelling.item.showblocktool.HistoryItem;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.utils.ShareUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemBlockEntity extends AbstractTransformBlockEntity implements ITransformItemDataInventory {
   private final List<TransformItemData> transformData = new ArrayList<>();

   public ItemBlockEntity(BlockPos blockPos, BlockState blockState) {
      super(BlockEntityRegistry.ITEM_BLOCK_ENTITY, blockPos, blockState);
      this.transformData.add(new TransformItemData());
      this.slot = 0;
   }

   @NotNull
   public TransformItemData getTransFormDataNow() {
      return this.getTransformData(this.slot);
   }

   @Override
   public void setSlot(int slot) {
      if (slot >= this.transformData.size()) {
         for (int i = slot - this.transformData.size() + 1; i > 0; i--) {
            this.transformData.add(new TransformItemData());
         }
      }

      this.slot = slot;
   }

   @Override
   public void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      input.read("transformData", TransformItemData.TRANSFORM_ITEM_DATA_CODEC.listOf()).ifPresent(list -> {
         this.transformData.clear();
         this.transformData.addAll(list);
      });
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      List<TransformItemData> nonEmptyData = this.transformData.stream().filter(data -> !data.itemStack.isEmpty()).toList();
      if (!nonEmptyData.isEmpty()) {
         output.store("transformData", TransformItemData.TRANSFORM_ITEM_DATA_CODEC.listOf(), nonEmptyData);
      }
   }

   @Nullable
   @Override
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @NotNull
   @Override
   public CompoundTag getUpdateTag(@NotNull Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   @Override
   public void writeBlockState(ItemStack itemStack, BlockState blockState) {
      BlockItemStateProperties blockItemStateProperties = BlockItemStateProperties.EMPTY;
      itemStack.set(
         DataComponents.BLOCK_STATE,
         blockItemStateProperties.with(YuushyaBlockStates.LIT, (Integer)blockState.getValue(YuushyaBlockStates.LIT))
            .with(YuushyaBlockStates.SHAPES, (BlockShape)blockState.getValue(YuushyaBlockStates.SHAPES))
            .with(AbstractTransformBlock.ENABLE_AO, (Boolean)blockState.getValue(AbstractTransformBlock.ENABLE_AO))
            .with(AbstractTransformBlock.ENABLE_SPECIAL_RENDER, (Boolean)blockState.getValue(AbstractTransformBlock.ENABLE_SPECIAL_RENDER))
      );
   }

   public void setRemoved() {
      if (this.level != null && this.level.isClientSide()) {
         com.yuushya.modelling.fabric.YuushyaClientHooks.onBlockEntityRemoved(this);
         if (!this.isEmpty()) {
            String res = ShareUtils.transferItems(this.getTransformData());
            ShareUtils.ShareItemInformation information = ShareUtils.fromItems(res);
            if (this.level != null) {
               String name = this.level.dimension().identifier() + "/" + this.getBlockPos().toShortString();
               HistoryItem.HISTORY_ITEMBLOCK_ITEM_MAP.put(name, new EngraveItemResult(name, information, this.level.registryAccess()));
            }
         }
      }

      super.setRemoved();
   }

   @Generated
   @Override
   public List<TransformItemData> getTransformData() {
      return this.transformData;
   }
}
