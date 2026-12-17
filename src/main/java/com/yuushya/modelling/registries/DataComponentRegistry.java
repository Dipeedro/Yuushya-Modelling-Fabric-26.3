package com.yuushya.modelling.registries;

import com.yuushya.modelling.Yuushya;
import java.util.function.UnaryOperator;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;

public class DataComponentRegistry {
   public static final DataComponentType<Integer> TRANS_DIRECTION = register(
      "trans", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DataComponentType<BlockState> BLOCKSTATE = register("blockstate", builder -> builder.persistent(BlockState.CODEC));
   public static final DataComponentType<CustomData> TRANSFORM_DATA = register("transfrom_data", builder -> builder.persistent(CustomData.CODEC));
   public static final DataComponentType<Integer> COLOR_DATA = register(
      "color_data", builder -> builder.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT)
   );
   public static final DataComponentType<CompoundTag> SHAPE_DATA = register(
      "shape_data", builder -> builder.persistent(CompoundTag.CODEC).networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
   );

   private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
      ResourceKey<DataComponentType<?>> key = ResourceKey.create(Registries.DATA_COMPONENT_TYPE, Yuushya.yuushyaId(name));
      return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, key, builder.apply(DataComponentType.builder()).build());
   }

   public static void register() {
   }
}
