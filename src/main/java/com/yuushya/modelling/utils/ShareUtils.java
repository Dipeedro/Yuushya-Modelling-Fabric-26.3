package com.yuushya.modelling.utils;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.blockentity.transformData.TransformItemData;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class ShareUtils {
   public static final Gson GSON = new GsonBuilder()
      .disableHtmlEscaping()
      .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
      .serializeSpecialFloatingPointValues()
      .create();

   public static int getABGR(int rgb) {
      int a = rgb >> 24 & 0xFF;
      int r = rgb >> 16 & 0xFF;
      int g = rgb >> 8 & 0xFF;
      int b = rgb & 0xFF;
      return a << 24 | b << 16 | g << 8 | r;
   }

   private static double sanitizeDouble(double value, double defaultValue) {
      return !Double.isNaN(value) && !Double.isInfinite(value) ? value : defaultValue;
   }

   private static float sanitizeFloat(float value, float defaultValue) {
      return !Float.isNaN(value) && !Float.isInfinite(value) ? value : defaultValue;
   }

   public static String transfer(List<TransformBlockData> transformDataList) {
      ShareUtils.ShareBlockInformation shareBlockInformation = ShareUtils.ShareBlockInformation.from(transformDataList);
      return GSON.toJson(shareBlockInformation, ShareUtils.ShareBlockInformation.class);
   }

   public static String transferItems(List<TransformItemData> transformDataList) {
      ShareUtils.ShareItemInformation shareInformation = ShareUtils.ShareItemInformation.from(transformDataList);
      return GSON.toJson(shareInformation, ShareUtils.ShareItemInformation.class);
   }

   public static String transferText(List<TransformTextData> transformDataList) {
      ShareUtils.SharedTextInformation sharedTextInformation = ShareUtils.SharedTextInformation.from(transformDataList);
      return GSON.toJson(sharedTextInformation, ShareUtils.SharedTextInformation.class);
   }

   public static ShareUtils.ShareBlockInformation from(String json) {
      return (ShareUtils.ShareBlockInformation)GSON.fromJson(json, ShareUtils.ShareBlockInformation.class);
   }

   public static ShareUtils.ShareItemInformation fromItems(String json) {
      return (ShareUtils.ShareItemInformation)GSON.fromJson(json, ShareUtils.ShareItemInformation.class);
   }

   public static ShareUtils.SharedTextInformation fromText(String json) {
      return (ShareUtils.SharedTextInformation)GSON.fromJson(json, ShareUtils.SharedTextInformation.class);
   }

   public static CompoundTag jsonToCompoundTag(JsonElement json) {
      DataResult<CompoundTag> result = CompoundTag.CODEC.parse(JsonOps.INSTANCE, json);
      return result.result().orElse(new CompoundTag());
   }

   public record ShareBlockInformation(Set<String> mods, List<ShareUtils.ShareBlockInformation.ShareData> blocks) {
      public static ShareUtils.ShareBlockInformation from(List<TransformBlockData> transformDataList) {
         Set<String> modIds = new HashSet<>();
         List<ShareUtils.ShareBlockInformation.ShareData> shareDataList = new ArrayList<>();

         for (TransformBlockData data : transformDataList) {
            String namespace = BuiltInRegistries.BLOCK.getKey(data.blockState.getBlock()).getNamespace();
            if (!"minecraft".equals(namespace)) {
               modIds.add(namespace);
            }

            shareDataList.add(ShareUtils.ShareBlockInformation.ShareData.from(data));
         }

         return new ShareUtils.ShareBlockInformation(modIds, shareDataList);
      }

      public void transfer(List<TransformBlockData> transformDataList) {
         if (!transformDataList.isEmpty()) {
            transformDataList.clear();
         }

         for (ShareUtils.ShareBlockInformation.ShareData data : this.blocks) {
            transformDataList.add(data.transfer());
         }
      }

      public record ShareData(
         List<Double> pos, List<Float> rot, List<Float> scales, ShareUtils.ShareBlockInformation.ShareData.ShareBlockState blockState, boolean isShown
      ) {
         public static ShareUtils.ShareBlockInformation.ShareData from(TransformBlockData data) {
            return new ShareUtils.ShareBlockInformation.ShareData(
               List.of(ShareUtils.sanitizeDouble(data.pos.x, 0.0), ShareUtils.sanitizeDouble(data.pos.y, 0.0), ShareUtils.sanitizeDouble(data.pos.z, 0.0)),
               List.of(ShareUtils.sanitizeFloat(data.rot.x, 0.0F), ShareUtils.sanitizeFloat(data.rot.y, 0.0F), ShareUtils.sanitizeFloat(data.rot.z, 0.0F)),
               List.of(
                  ShareUtils.sanitizeFloat(data.scales.x, 1.0F), ShareUtils.sanitizeFloat(data.scales.y, 1.0F), ShareUtils.sanitizeFloat(data.scales.z, 1.0F)
               ),
               ShareUtils.ShareBlockInformation.ShareData.ShareBlockState.from(data.blockState),
               data.isShown
            );
         }

         public TransformBlockData transfer() {
            this.pos.add(0.0);
            this.pos.add(0.0);
            this.pos.add(0.0);
            this.rot.add(0.0F);
            this.rot.add(0.0F);
            this.rot.add(0.0F);
            this.scales.add(1.0F);
            this.scales.add(1.0F);
            this.scales.add(1.0F);
            return new TransformBlockData(
               new Vector3d(this.pos.get(0), this.pos.get(1), this.pos.get(2)),
               new Vector3f(this.rot.get(0), this.rot.get(1), this.rot.get(2)),
               new Vector3f(this.scales.get(0), this.scales.get(1), this.scales.get(2)),
               this.blockState.transfer(),
               this.isShown
            );
         }

         public record ShareBlockState(String name, Map<String, String> properties) {
            public static ShareUtils.ShareBlockInformation.ShareData.ShareBlockState from(BlockState state) {
               String name = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
               Map<String, String> properties = new HashMap<>();
               state.getValues().forEach(value -> {
                  String[] split = value.toString().split("=");
                  properties.put(split[0], split[1]);
               });
               return new ShareUtils.ShareBlockInformation.ShareData.ShareBlockState(name, properties);
            }

            private static <S extends StateHolder<?, S>, T extends Comparable<T>> S setValueHelper(S stateHolder, Property<T> property, String value) {
               return property.getValue(value).map(t -> (S)stateHolder.setValue(property, t)).orElse(stateHolder);
            }

            private static <T extends Comparable<T>> String getName(Property<T> property, Comparable<T> value) {
               return property.getName((T) value);
            }

            public BlockState transfer() {
               Reference<Block> blockReference = (Reference<Block>)BuiltInRegistries.BLOCK.get(Identifier.parse(this.name)).orElse(null);
               if (blockReference == null) {
                  return Blocks.AIR.defaultBlockState();
               } else {
                  Block block = (Block)blockReference.value();
                  BlockState blockState = block.defaultBlockState();
                  StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();

                  for (String string : this.properties.keySet()) {
                     Property<?> property = stateDefinition.getProperty(string);
                     if (property != null) {
                        blockState = setValueHelper(blockState, property, this.properties.get(string));
                     }
                  }

                  return blockState;
               }
            }
         }
      }
   }

   public record ShareItemInformation(Set<String> mods, List<ShareUtils.ShareItemInformation.ItemShareData> items) {
      public static ShareUtils.ShareItemInformation from(List<TransformItemData> transformDataList) {
         Set<String> modIds = new HashSet<>();
         List<ShareUtils.ShareItemInformation.ItemShareData> shareDataList = new ArrayList<>();

         for (TransformItemData data : transformDataList) {
            String namespace = BuiltInRegistries.ITEM.getKey(data.itemStack.getItem()).getNamespace();
            if (!"minecraft".equals(namespace)) {
               modIds.add(namespace);
            }

            shareDataList.add(ShareUtils.ShareItemInformation.ItemShareData.from(data));
         }

         return new ShareUtils.ShareItemInformation(modIds, shareDataList);
      }

      public void transferItems(List<TransformItemData> transformDataList) {
         if (!transformDataList.isEmpty()) {
            transformDataList.clear();
         }

         for (ShareUtils.ShareItemInformation.ItemShareData data : this.items) {
            transformDataList.add(data.transfer());
         }
      }

      public record ItemShareData(
         List<Double> pos,
         List<Float> rot,
         List<Float> scales,
         ShareUtils.ShareItemInformation.ItemShareData.ShareItemStack itemStack,
         int color,
         boolean isShown,
         boolean enableBlock
      ) {
         public static ShareUtils.ShareItemInformation.ItemShareData from(TransformItemData data) {
            return new ShareUtils.ShareItemInformation.ItemShareData(
               List.of(ShareUtils.sanitizeDouble(data.pos.x(), 0.0), ShareUtils.sanitizeDouble(data.pos.y(), 0.0), ShareUtils.sanitizeDouble(data.pos.z(), 0.0)),
               List.of(ShareUtils.sanitizeFloat(data.rot.x(), 0.0F), ShareUtils.sanitizeFloat(data.rot.y(), 0.0F), ShareUtils.sanitizeFloat(data.rot.z(), 0.0F)),
               List.of(
                  ShareUtils.sanitizeFloat(data.scales.x(), 1.0F),
                  ShareUtils.sanitizeFloat(data.scales.y(), 1.0F),
                  ShareUtils.sanitizeFloat(data.scales.z(), 1.0F)
               ),
               ShareUtils.ShareItemInformation.ItemShareData.ShareItemStack.from(data.itemStack),
               data.color,
               data.isShown,
               data.enableBlock
            );
         }

         public TransformItemData transfer() {
            List<Double> posList = new ArrayList<>(this.pos);
            List<Float> rotList = new ArrayList<>(this.rot);
            List<Float> scalesList = new ArrayList<>(this.scales);
            posList.add(0.0);
            posList.add(0.0);
            posList.add(0.0);
            rotList.add(0.0F);
            rotList.add(0.0F);
            rotList.add(0.0F);
            scalesList.add(1.0F);
            scalesList.add(1.0F);
            scalesList.add(1.0F);
            return new TransformItemData(
               new Vector3d(posList.get(0), posList.get(1), posList.get(2)),
               new Vector3f(rotList.get(0), rotList.get(1), rotList.get(2)),
               new Vector3f(scalesList.get(0), scalesList.get(1), scalesList.get(2)),
               this.itemStack.transfer(),
               this.color,
               this.isShown,
               this.enableBlock
            );
         }

         public record ShareItemStack(String name, JsonElement jsonElement) {
            public static ShareUtils.ShareItemInformation.ItemShareData.ShareItemStack from(ItemStack stack) {
               Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
               // Fabric port: sem acesso ao Minecraft cliente no main; usa NbtOps puro
               DynamicOps<Tag> instance = NbtOps.INSTANCE;

               Tag tag = (Tag)ItemStack.OPTIONAL_CODEC.encodeStart(instance, stack).result().orElse(new CompoundTag());
               String asString = tag.toString();
               JsonPrimitive jsonPrimitive = new JsonPrimitive(asString);
               return new ShareUtils.ShareItemInformation.ItemShareData.ShareItemStack(itemId.toString(), jsonPrimitive);
            }

            public ItemStack transfer() {
               String snbtFromJson = this.jsonElement.getAsJsonPrimitive().getAsString();

               CompoundTag compoundTag;
               try {
                  compoundTag = TagParser.parseCompoundFully(snbtFromJson);
               } catch (Exception var4) {
                  compoundTag = new CompoundTag();
               }

               Pair<ItemStack, Tag> itemStackJsonElementPair = ItemStack.OPTIONAL_CODEC
                  .decode(NbtOps.INSTANCE, compoundTag)
                  .result()
                  .orElse(Pair.of(ItemStack.EMPTY, new CompoundTag()));
               return (ItemStack)itemStackJsonElementPair.getFirst();
            }
         }
      }
   }

   public record SharedTextInformation(Set<String> mods, List<ShareUtils.SharedTextInformation.TextShareData> texts) {
      public static ShareUtils.SharedTextInformation from(List<TransformTextData> transformDataList) {
         Set<String> modIds = new HashSet<>();
         List<ShareUtils.SharedTextInformation.TextShareData> shareDataList = new ArrayList<>();

         for (TransformTextData data : transformDataList) {
            shareDataList.add(ShareUtils.SharedTextInformation.TextShareData.from(data));
         }

         return new ShareUtils.SharedTextInformation(modIds, shareDataList);
      }

      public void transferTexts(List<TransformTextData> transformDataList) {
         if (!transformDataList.isEmpty()) {
            transformDataList.clear();
         }

         for (ShareUtils.SharedTextInformation.TextShareData data : this.texts) {
            transformDataList.add(data.transfer());
         }
      }

      public record TextShareData(
         List<Double> pos, List<Float> rot, List<Float> scales, List<String> textLines, boolean isCulled, boolean isMirror, boolean isShown
      ) {
         public static ShareUtils.SharedTextInformation.TextShareData from(TransformTextData data) {
            return new ShareUtils.SharedTextInformation.TextShareData(
               List.of(ShareUtils.sanitizeDouble(data.pos.x, 0.0), ShareUtils.sanitizeDouble(data.pos.y, 0.0), ShareUtils.sanitizeDouble(data.pos.z, 0.0)),
               List.of(ShareUtils.sanitizeFloat(data.rot.x(), 0.0F), ShareUtils.sanitizeFloat(data.rot.y(), 0.0F), ShareUtils.sanitizeFloat(data.rot.z(), 0.0F)),
               List.of(
                  ShareUtils.sanitizeFloat(data.scales.x(), 1.0F),
                  ShareUtils.sanitizeFloat(data.scales.y(), 1.0F),
                  ShareUtils.sanitizeFloat(data.scales.z(), 1.0F)
               ),
               new ArrayList<>(data.textLines),
               data.isCulled,
               data.isMirror,
               data.isShown
            );
         }

         public TransformTextData transfer() {
            List<Double> posList = new ArrayList<>(this.pos);
            List<Float> rotList = new ArrayList<>(this.rot);
            List<Float> scalesList = new ArrayList<>(this.scales);
            posList.add(0.0);
            posList.add(0.0);
            posList.add(0.0);
            rotList.add(0.0F);
            rotList.add(0.0F);
            rotList.add(0.0F);
            scalesList.add(1.0F);
            scalesList.add(1.0F);
            scalesList.add(1.0F);
            return new TransformTextData(
               new Vector3d(posList.get(0), posList.get(1), posList.get(2)),
               new Vector3f(rotList.get(0), rotList.get(1), rotList.get(2)),
               new Vector3f(scalesList.get(0), scalesList.get(1), scalesList.get(2)),
               new ArrayList<>(this.textLines),
               this.isCulled,
               this.isMirror,
               this.isShown
            );
         }
      }
   }

   public static class StringSerialization {
      public static CompoundTag transfer(String string) throws CommandSyntaxException {
         return TagParser.parseCompoundFully(string);
      }

      public static String from(CompoundTag tag) {
         return tag.toString();
      }
   }
}
