package com.yuushya.modelling.utils;

import com.yuushya.modelling.blockentity.showblock.ShowBlock;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntity;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.Property.Value;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class YuushyaUtils {
   public static void mirror(Vector3d pos, Quaternionf rot, YuushyaUtils.MirrorFace face) {
      switch (face) {
         case X:
            pos.x = -pos.x;
            rot.x = -rot.x;
            rot.w = -rot.w;
            break;
         case Y:
            pos.y = -pos.y;
            rot.y = -rot.y;
            rot.w = -rot.w;
            break;
         case Z:
            pos.z = -pos.z;
            rot.z = -rot.z;
            rot.w = -rot.w;
      }
   }

   public static double normalizeAngle(double degrees) {
      degrees %= 360.0;
      if (degrees < 0.0) {
         degrees += 360.0;
      }

      return degrees;
   }

   public static int encodeTintWithState(int tint, BlockState state) {
      return Block.getId(state) << 8 | tint;
   }

   public static BlockState getBlockState(BlockState blockState, LevelAccessor world, BlockPos blockPos) {
      if (blockState.getBlock() instanceof ShowBlock) {
         ShowBlockEntity blockEntity = (ShowBlockEntity)world.getBlockEntity(blockPos);
         return blockEntity.getTransFormDataNow().blockState;
      } else {
         return blockState;
      }
   }

   public static String getBlockStateProperties(BlockState blockState) {
      StringBuilder builder = new StringBuilder();
      if (!blockState.isSingletonState()) {
         builder.append('[');
         builder.append(blockState.getValues().<CharSequence>map(Value::toString).collect(Collectors.joining(",")));
         builder.append(']');
      }

      return builder.toString();
   }

   public static ListTag toListTag(Number... values) {
      ListTag listTag = new ListTag();
      Arrays.stream(values).toList().forEach(e -> {
         if (e instanceof Float e1) {
            listTag.add(FloatTag.valueOf(e1));
         } else if (e instanceof Double e1) {
            listTag.add(DoubleTag.valueOf(e1));
         }
      });
      return listTag;
   }

   public static ListTag toDoubleListTag(Vector3f values) {
      ListTag listTag = new ListTag();
      listTag.add(DoubleTag.valueOf(values.x()));
      listTag.add(DoubleTag.valueOf(values.y()));
      listTag.add(DoubleTag.valueOf(values.z()));
      return listTag;
   }

   public static CompoundTag itemStackTag(ItemStack stack, Provider registries) {
      if (stack.isEmpty()) {
         return new CompoundTag();
      } else {
         CompoundTag compoundTag = new CompoundTag();
         return (CompoundTag)DeprecatedMethod.save(registries, compoundTag, stack);
      }
   }

   public static BlockState readBlockState(CompoundTag tag) {
      if (!tag.contains("Name")) {
         return Blocks.AIR.defaultBlockState();
      } else {
         BlockState[] blockState = new BlockState[1];
         BuiltInRegistries.BLOCK.get(Identifier.parse(tag.getString("Name").orElse(""))).ifPresent(blockReference -> {
            Block block = (Block)blockReference.value();
            blockState[0] = block.defaultBlockState();
            if (tag.contains("Properties")) {
               CompoundTag compoundTag = tag.getCompound("Properties").orElse(new CompoundTag());
               StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();

               for (String string : compoundTag.keySet()) {
                  Property<?> property = stateDefinition.getProperty(string);
                  if (property != null) {
                     blockState[0] = setValueHelper(blockState[0], property, string, compoundTag, tag);
                  }
               }
            }
         });
         return blockState[0];
      }
   }

   private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(
      S stateHolder, Property<T> property, String propertyName, CompoundTag propertiesTag, CompoundTag blockStateTag
   ) {
      Optional<T> optional = property.getValue(propertiesTag.getString(propertyName).orElse(""));
      return optional.<S>map(t -> (S)stateHolder.setValue(property, t)).orElse(stateHolder);
   }

   public static enum MirrorFace {
      X,
      Y,
      Z;
   }
}
