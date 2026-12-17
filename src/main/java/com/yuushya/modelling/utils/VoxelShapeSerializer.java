package com.yuushya.modelling.utils;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.concurrent.ExecutionException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VoxelShapeSerializer {
   private static final String BOXES_KEY = "Boxes";
   private static final Cache<CompoundTag, VoxelShape> SHAPE_CACHE = CacheBuilder.newBuilder().weakValues().maximumSize(500L).build();

   public static CompoundTag serializeVoxelShape(VoxelShape shape) {
      CompoundTag tag = new CompoundTag();
      ListTag boxesList = new ListTag();
      shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
         ListTag box = new ListTag();
         box.add(DoubleTag.valueOf(x1));
         box.add(DoubleTag.valueOf(y1));
         box.add(DoubleTag.valueOf(z1));
         box.add(DoubleTag.valueOf(x2));
         box.add(DoubleTag.valueOf(y2));
         box.add(DoubleTag.valueOf(z2));
         boxesList.add(box);
      });
      tag.put("Boxes", boxesList);
      return tag;
   }

   public static VoxelShape deserializeVoxelShape(CompoundTag tag) {
      if (!tag.contains("Boxes")) {
         return Shapes.empty();
      } else {
         try {
            return (VoxelShape)SHAPE_CACHE.get(tag, () -> deserializeBoxes(tag));
         } catch (ExecutionException var2) {
            return deserializeBoxes(tag);
         }
      }
   }

   private static VoxelShape deserializeBoxes(CompoundTag tag) {
      if (!tag.contains("Boxes")) {
         return Shapes.empty();
      } else {
         ListTag boxesList = tag.getList("Boxes").orElse(new ListTag());
         if (boxesList.isEmpty()) {
            return Shapes.empty();
         } else {
            VoxelShape result = Shapes.empty();

            for (Tag boxTag : boxesList) {
               ListTag box = (ListTag)boxTag;
               double x1 = box.getDouble(0).orElse(0.0);
               double y1 = box.getDouble(1).orElse(0.0);
               double z1 = box.getDouble(2).orElse(0.0);
               double x2 = box.getDouble(3).orElse(0.0);
               double y2 = box.getDouble(4).orElse(0.0);
               double z2 = box.getDouble(5).orElse(0.0);
               VoxelShape boxShape = Shapes.box(x1, y1, z1, x2, y2, z2);
               result = Shapes.joinUnoptimized(result, boxShape, BooleanOp.OR);
            }

            return result.optimize();
         }
      }
   }

   public static int getBoxCount(CompoundTag tag) {
      return !tag.contains("Boxes") ? 0 : tag.getList("Boxes").orElse(new ListTag()).size();
   }

   public static boolean isEmpty(CompoundTag tag) {
      return !tag.contains("Boxes") ? true : tag.getList("Boxes").isEmpty();
   }

   public static void clearCache() {
      SHAPE_CACHE.invalidateAll();
   }

   public static long getCacheSize() {
      return SHAPE_CACHE.size();
   }
}
