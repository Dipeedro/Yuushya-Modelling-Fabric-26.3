package com.yuushya.modelling.blockentity.transformData;

import java.util.Iterator;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

public interface ITransformItemDataInventory {
   static ITransformItemDataInventory of(List<TransformItemData> transformDatas) {
      return () -> transformDatas;
   }

   List<TransformItemData> getTransformData();

   default int size() {
      return this.getTransformData().size();
   }

   default boolean isEmpty() {
      Iterator var1 = this.getTransformData().iterator();
      if (var1.hasNext()) {
         TransformItemData transformData = (TransformItemData)var1.next();
         return transformData.itemStack.isEmpty();
      } else {
         return true;
      }
   }

   @NotNull
   default TransformItemData getTransformData(int slot) {
      return slot < this.size() ? this.getTransformData().get(slot) : this.getTransformData().get(Math.min(this.size() - 1, 0));
   }

   default void addTransformData(int slot, TransformItemData transformData) {
      if (slot < this.size()) {
         this.getTransformData().add(slot, transformData);
      } else {
         this.getTransformData().add(transformData);
      }
   }

   default void addTransformData(TransformItemData transformData) {
      this.getTransformData().add(transformData);
   }

   default void removeTransformData(int slot) {
      this.getTransformData(slot).set();
   }

   default void removeSlotBlockState(int slot) {
      this.getTransformData(slot).itemStack = Items.AIR.getDefaultInstance();
   }

   default void setTransformData(int slot, TransformItemData transformData) {
      this.getTransformData(slot).set(transformData);
   }

   default void setSlotBlockState(int slot, ItemStack itemStack) {
      this.getTransformData(slot).itemStack = itemStack;
   }

   default void setSlotShown(int slot, boolean isShown) {
      this.getTransformData(slot).isShown = isShown;
   }

   default void clear() {
      this.getTransformData().clear();
   }
}
