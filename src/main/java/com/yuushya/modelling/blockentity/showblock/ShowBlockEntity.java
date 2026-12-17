package com.yuushya.modelling.blockentity.showblock;

import com.yuushya.modelling.block.blockstate.YuushyaBlockStates;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntity;
import com.yuushya.modelling.blockentity.BlockShape;
import com.yuushya.modelling.blockentity.transformData.ITransformDataInventory;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.gui.engrave.EngraveBlockResult;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

public class ShowBlockEntity extends AbstractTransformBlockEntity implements ITransformDataInventory {
   private final List<TransformBlockData> transformData = new ArrayList<>();

   public ShowBlockEntity(BlockPos blockPos, BlockState blockState) {
      super(BlockEntityRegistry.SHOW_BLOCK_ENTITY, blockPos, blockState);
      this.transformData.add(new TransformBlockData());
      this.slot = 0;
   }

   @NotNull
   public TransformBlockData getTransFormDataNow() {
      return this.getTransformData(this.slot);
   }

   public void removeTransFormDataNow() {
      this.removeTransformData(this.slot);
   }

   public void setTransformDataNow(TransformBlockData transformData) {
      this.setTransformData(this.slot, transformData);
   }

   public void setSlotBlockStateNow(BlockState blockState) {
      this.setSlotBlockState(this.slot, blockState);
   }

   @Override
   public void setSlot(int slot) {
      if (slot >= this.transformData.size()) {
         for (int i = slot - this.transformData.size() + 1; i > 0; i--) {
            this.transformData.add(new TransformBlockData());
         }
      }

      this.slot = slot;
   }

   @Override
   public void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      input.read("transformData", TransformBlockData.TRANSFORM_BLOCK_DATA_CODEC.listOf()).ifPresent(list -> {
         this.transformData.clear();
         this.transformData.addAll(list);
      });
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.store("transformData", TransformBlockData.TRANSFORM_BLOCK_DATA_CODEC.listOf(), this.transformData);
   }

   @NotNull
   @Override
   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   @Override
   public void writeBlockState(ItemStack itemStack, BlockState blockState) {
      BlockItemStateProperties blockItemStateProperties = BlockItemStateProperties.EMPTY;
      itemStack.set(
         DataComponents.BLOCK_STATE,
         blockItemStateProperties.with(YuushyaBlockStates.LIT, (Integer)blockState.getValue(YuushyaBlockStates.LIT))
            .with(YuushyaBlockStates.SHAPES, (BlockShape)blockState.getValue(YuushyaBlockStates.SHAPES))
      );
   }

   public void setRemoved() {
      if (this.level != null && !this.isEmpty() && this.level.isClientSide()) {
         String res = ShareUtils.transfer(this.getTransformData());
         ShareUtils.ShareBlockInformation information = ShareUtils.from(res);
         if (this.level != null) {
            String name = this.level.dimension().identifier() + "/" + this.getBlockPos().toShortString();
            HistoryItem.HISTORY_SHOWBLOCK_MAP.put(name, new EngraveBlockResult(name, information, this.level.registryAccess()));
         }
      }

      super.setRemoved();
   }

   @Generated
   @Override
   public List<TransformBlockData> getTransformData() {
      return this.transformData;
   }
}
