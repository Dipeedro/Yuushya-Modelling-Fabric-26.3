package com.yuushya.modelling.blockentity.textblock;

import com.yuushya.modelling.block.blockstate.YuushyaBlockStates;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntity;
import com.yuushya.modelling.blockentity.BlockShape;
import com.yuushya.modelling.blockentity.transformData.ITransformTextDataInventory;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.gui.engrave.EngraveTextResult;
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

public class TextBlockEntity extends AbstractTransformBlockEntity implements ITransformTextDataInventory {
   private final List<TransformTextData> transformData = new ArrayList<>();

   public TextBlockEntity(BlockPos blockPos, BlockState blockState) {
      super(BlockEntityRegistry.TEXT_BLOCK_ENTITY, blockPos, blockState);
      this.transformData.add(new TransformTextData());
      this.slot = 0;
   }

   @NotNull
   public TransformTextData getTransFormDataNow() {
      return this.getTransformData(this.slot);
   }

   @Override
   public void setSlot(int slot) {
      if (slot >= this.transformData.size()) {
         for (int i = slot - this.transformData.size() + 1; i > 0; i--) {
            this.transformData.add(new TransformTextData());
         }
      }

      this.slot = slot;
   }

   @Override
   public void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      input.read("transformData", TransformTextData.TRANSFORM_TEXT_DATA_CODEC.listOf()).ifPresent(list -> {
         this.transformData.clear();
         this.transformData.addAll(list);
      });
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.store("transformData", TransformTextData.TRANSFORM_TEXT_DATA_CODEC.listOf(), this.transformData);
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
      );
   }

   public void setRemoved() {
      if (this.level != null && this.level.isClientSide() && !this.isEmpty()) {
         String res = ShareUtils.transferText(this.getTransformData());
         ShareUtils.SharedTextInformation information = ShareUtils.fromText(res);
         if (this.level != null) {
            String name = this.level.dimension().identifier() + "/" + this.getBlockPos().toShortString();
            HistoryItem.HISTORY_TEXTBLOCK_TEXT_MAP.put(name, new EngraveTextResult(name, information, this.level.registryAccess()));
         }
      }

      super.setRemoved();
   }

   @Generated
   @Override
   public List<TransformTextData> getTransformData() {
      return this.transformData;
   }
}
