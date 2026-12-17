package com.yuushya.modelling.network;

import com.yuushya.modelling.gui.AbstractEngraveMenu;
import com.yuushya.modelling.gui.engrave.IEngraveResult;
import java.util.Optional;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.yuushya.modelling.fabric.YuushyaClientHooks;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record TransformDataListPacket(String name, TypedEntityData<BlockEntityType<?>> typeData) implements CustomPacketPayload {
   public static final Identifier TRANSFORM_DATA_LIST_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "transform_data_list_packet");
   public static final Type<TransformDataListPacket> TYPE = new Type(TRANSFORM_DATA_LIST_PACKET_ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, TransformDataListPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.STRING_UTF8,
      TransformDataListPacket::name,
      TypedEntityData.streamCodec(ByteBufCodecs.registry(Registries.BLOCK_ENTITY_TYPE)),
      TransformDataListPacket::typeData,
      TransformDataListPacket::new
   );

   public static void sendToServerSide(IEngraveResult itemResult) {
      String name = itemResult.getName();
      ItemStack resultItem = itemResult.getResultItem();
      TypedEntityData<BlockEntityType<?>> typedEntityData = (TypedEntityData<BlockEntityType<?>>)resultItem.get(DataComponents.BLOCK_ENTITY_DATA);
      if (name == null || typedEntityData == null) {
         // Nunca mandar payload com campo null: o encode explode no Netty e derruba a conexão.
         com.yuushya.modelling.Yuushya.LOG_LOGGER.error(
            "Yuushya: entrada sem dados de bloco (name={}, typeData={}), packet não enviado", name, typedEntityData);
         return;
      }
      YuushyaClientHooks.sendToServer(new TransformDataListPacket(name, typedEntityData));
   }

   public static void handler(TransformDataListPacket packet, PayloadContext ctx) {
      ctx.enqueueWork(() -> {
         Player player = ctx.player();
         if (player.containerMenu instanceof AbstractEngraveMenu menu) {
            if (!menu.stillValid(player)) {
               return;
            }
            String itemType = switch (menu.getBlockType()) {
               case BLOCK -> "itemblock";
               case ITEM -> "showblock";
               case TEXT -> "textblock";
            };
            Optional<Reference<Item>> itemReference = BuiltInRegistries.ITEM.get(Identifier.fromNamespaceAndPath("yuushya", itemType));
            if (itemReference.isPresent()) {
               ItemStack itemStack = ((Item)itemReference.get().value()).getDefaultInstance();
               itemStack.set(DataComponents.ITEM_NAME, Component.literal(packet.name));
               itemStack.set(DataComponents.BLOCK_ENTITY_DATA, packet.typeData);
               menu.setupResultSlotServer(itemStack);
            }
         }
      });
   }

   @NotNull
   public Type<TransformDataListPacket> type() {
      return TYPE;
   }
}
