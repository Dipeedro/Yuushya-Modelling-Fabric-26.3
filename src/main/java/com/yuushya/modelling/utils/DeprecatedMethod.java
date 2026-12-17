package com.yuushya.modelling.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.yuushya.modelling.Yuushya;
import java.util.Optional;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.ProblemReporter.ScopedCollector;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jetbrains.annotations.Nullable;

public class DeprecatedMethod {
   private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

   public static Optional<ItemStack> parse(Provider lookupProvider, Tag tag) {
      return ItemStack.CODEC
         .parse(lookupProvider.createSerializationContext(NbtOps.INSTANCE), tag)
         .resultOrPartial(p_330102_ -> Yuushya.LOG_LOGGER.error("Tried to load invalid item: '{}'", p_330102_));
   }

   public static ItemStack parseOptional(Provider lookupProvider, CompoundTag tag) {
      return tag.isEmpty() ? ItemStack.EMPTY : parse(lookupProvider, tag).orElse(ItemStack.EMPTY);
   }

   public static Tag save(Provider levelRegistryAccess, Tag outputTag, ItemStack stack) {
      if (stack.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      } else {
         return wrapEncodingExceptions(stack, ItemStack.CODEC, levelRegistryAccess, outputTag);
      }
   }

   public static Tag save(Provider levelRegistryAccess, ItemStack stack) {
      if (stack.isEmpty()) {
         throw new IllegalStateException("Cannot encode empty ItemStack");
      } else {
         return wrapEncodingExceptions(stack, ItemStack.CODEC, levelRegistryAccess);
      }
   }

   public static <T extends DataComponentHolder> Tag wrapEncodingExceptions(T componentHolder, Codec<T> codec, Provider provider) {
      try {
         return (Tag)codec.encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), componentHolder).getOrThrow();
      } catch (Exception var4) {
         logDataComponentSaveError(componentHolder, var4, null);
         throw var4;
      }
   }

   public static <T extends DataComponentHolder> Tag wrapEncodingExceptions(T componentHolder, Codec<T> codec, Provider provider, Tag tag) {
      try {
         return (Tag)codec.encode(componentHolder, provider.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
      } catch (Exception var5) {
         logDataComponentSaveError(componentHolder, var5, tag);
         throw var5;
      }
   }

   public static void logDataComponentSaveError(DataComponentHolder componentHolder, Exception original, @Nullable Tag tag) {
      StringBuilder cause = new StringBuilder("Error saving [" + componentHolder + "]. Original cause: " + original);
      cause.append("\nWith components:\n{");
      componentHolder.getComponents().forEach(component -> cause.append("\n\t").append(component));
      cause.append("\n}");
      if (tag != null) {
         cause.append("\nWith tag: ").append(tag);
      }

      Util.logAndPauseIfInIde(cause.toString());
   }

   static MutableComponent deserialize(JsonElement json, Provider provider) {
      return (MutableComponent)ComponentSerialization.CODEC
         .parse(provider.createSerializationContext(JsonOps.INSTANCE), json)
         .getOrThrow(JsonParseException::new);
   }

   static JsonElement serialize(Component component, Provider provider) {
      return (JsonElement)ComponentSerialization.CODEC
         .encodeStart(provider.createSerializationContext(JsonOps.INSTANCE), component)
         .getOrThrow(JsonParseException::new);
   }

   public static String toJson(Component component, Provider registries) {
      return GSON.toJson(serialize(component, registries));
   }

   @Nullable
   public static MutableComponent fromJson(String json, Provider registries) {
      JsonElement jsonelement = JsonParser.parseString(json);
      return jsonelement == null ? null : deserialize(jsonelement, registries);
   }

   public static void saveToItem(BlockEntity blockEntity, ItemStack stack, Provider registries) {
      ScopedCollector reporter = new ScopedCollector(blockEntity.problemPath(), Yuushya.SLF_LOGGER);

      try {
         TagValueOutput output = TagValueOutput.createWithContext(reporter, registries);
         blockEntity.saveCustomOnly(output);
         blockEntity.saveCustomOnly(output);
         BlockItem.setBlockEntityData(stack, blockEntity.getType(), output);
         stack.applyComponents(blockEntity.collectComponents());
      } catch (Throwable var7) {
         try {
            reporter.close();
         } catch (Throwable var6) {
            var7.addSuppressed(var6);
         }

         throw var7;
      }

      reporter.close();
   }
}
