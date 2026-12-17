package com.yuushya.modelling.blockentity.transformData;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface ITransformTextDataInventory {
   static ITransformTextDataInventory of(List<TransformTextData> transformDatas) {
      return () -> transformDatas;
   }

   List<TransformTextData> getTransformData();

   default int size() {
      return this.getTransformData().size();
   }

   default boolean isEmpty() {
      for (TransformTextData transformData : this.getTransformData()) {
         if (!transformData.textLines.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @NotNull
   default TransformTextData getTransformData(int slot) {
      return slot < this.size() ? this.getTransformData().get(slot) : this.getTransformData().get(Math.min(this.size() - 1, 0));
   }

   default void addTransformData(int slot, TransformTextData transformData) {
      if (slot < this.size()) {
         this.getTransformData().add(slot, transformData);
      } else {
         this.getTransformData().add(transformData);
      }
   }

   default void addTransformData(TransformTextData transformData) {
      this.getTransformData().add(transformData);
   }

   default void removeTransformData(int slot) {
      this.getTransformData(slot).set();
   }

   default void removeSlotTextLines(int slot) {
      this.getTransformData(slot).textLines.clear();
   }

   default void setTransformData(int slot, TransformTextData transformData) {
      this.getTransformData(slot).set(transformData);
   }

   default void setSlotTextLines(int slot, List<String> textLines) {
      this.getTransformData(slot).textLines = new ArrayList<>(textLines);
   }

   default void setSlotShown(int slot, boolean isShown) {
      this.getTransformData(slot).isShown = isShown;
   }

   default void clear() {
      this.getTransformData().clear();
   }
}
