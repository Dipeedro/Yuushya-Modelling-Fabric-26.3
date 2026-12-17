package com.yuushya.modelling.blockentity;

import com.yuushya.modelling.utils.VoxelShapeSerializer;
import lombok.Generated;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractTransformBlockEntity extends BlockEntity {
   protected Integer slot = 0;
   protected boolean showFrame = false;
   protected int frameDisplayTimer = 0;
   protected boolean showText = false;
   protected int textDisplayTimer = 0;
   protected boolean showAxis = false;
   protected Axis highlightedAxis = null;
   protected int axisDisplayTimer = 0;
   protected VoxelShape customShape = Shapes.empty();

   public AbstractTransformBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
      super(blockEntityType, blockPos, blockState);
   }

   public int getSlot() {
      return this.slot;
   }

   public abstract void setSlot(int var1);

   public abstract void writeBlockState(ItemStack var1, BlockState var2);

   public void setShowFrame(boolean show) {
      this.showFrame = show;
   }

   public void triggerShowFrame() {
      this.showFrame = true;
      this.frameDisplayTimer = 5;
   }

   public void triggerShowText() {
      this.showText = true;
      this.textDisplayTimer = 5;
   }

   public void highlightAxis(Axis axis) {
      this.highlightedAxis = axis;
      this.showAxis = true;
      this.axisDisplayTimer = 5;
   }

   public void triggerShowAxis() {
      this.showAxis = true;
      this.axisDisplayTimer = 5;
   }

   public void saveChanged() {
      this.setChanged();
      if (this.getLevel() != null && !this.getLevel().isClientSide()) {
         this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 11);
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @NotNull
   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag compoundTag = super.getUpdateTag(registries);
      compoundTag.putByte("ControlSlot", this.slot.byteValue());
      return compoundTag;
   }

   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.putByte("ControlSlot", this.slot.byteValue());
      output.store("CustomShape", CompoundTag.CODEC, VoxelShapeSerializer.serializeVoxelShape(this.customShape));
   }

   public void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.slot = Integer.valueOf(input.getByteOr("ControlSlot", (byte)0));
      input.read("CustomShape", CompoundTag.CODEC).ifPresent(compoundTag -> this.customShape = VoxelShapeSerializer.deserializeVoxelShape(compoundTag));
      if (this.getLevel() != null && this.getLevel().isClientSide()) {
         this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 11);
      }
   }

   public static void serverTick(Level pLevel, BlockPos pPos, BlockState pState, AbstractTransformBlockEntity blockEntity) {
      if (blockEntity.frameDisplayTimer > 0) {
         blockEntity.frameDisplayTimer--;
         if (blockEntity.frameDisplayTimer <= 0) {
            blockEntity.showFrame = false;
         }
      }

      if (blockEntity.textDisplayTimer > 0) {
         blockEntity.textDisplayTimer--;
         if (blockEntity.textDisplayTimer <= 0) {
            blockEntity.showText = false;
         }
      }

      if (blockEntity.axisDisplayTimer > 0) {
         blockEntity.axisDisplayTimer--;
         if (blockEntity.axisDisplayTimer <= 0) {
            blockEntity.showAxis = false;
            blockEntity.highlightedAxis = null;
         }
      }
   }

   @Generated
   public boolean isShowFrame() {
      return this.showFrame;
   }

   @Generated
   public void setShowText(boolean showText) {
      this.showText = showText;
   }

   @Generated
   public boolean isShowText() {
      return this.showText;
   }

   @Generated
   public boolean isShowAxis() {
      return this.showAxis;
   }

   @Generated
   public Axis getHighlightedAxis() {
      return this.highlightedAxis;
   }

   @Generated
   public VoxelShape getCustomShape() {
      return this.customShape;
   }

   @Generated
   public void setCustomShape(VoxelShape customShape) {
      this.customShape = customShape;
   }
}
