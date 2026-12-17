package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import com.yuushya.modelling.blockentity.transformData.ItemTransformType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ItemStackPacket(BlockPos blockPos, int slot, ItemStack itemStack) implements CustomPacketPayload {
   public static final Identifier ITEM_DATA_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "item_data_packet");
   public static final Type<ItemStackPacket> TYPE = new Type(ITEM_DATA_PACKET_ID);
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemStackPacket> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      ItemStackPacket::blockPos,
      ByteBufCodecs.VAR_INT,
      ItemStackPacket::slot,
      ItemStack.STREAM_CODEC,
      ItemStackPacket::itemStack,
      ItemStackPacket::new
   );

   public static void handler(ItemStackPacket packet, PayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            if (ctx.player().level() instanceof ServerLevel serverLevel
               && serverLevel.hasChunkAt(packet.blockPos)
               && serverLevel.getBlockEntity(packet.blockPos) instanceof ItemBlockEntity itemBlockEntity) {
               ItemTransformType.ITEM_STACK.modify(itemBlockEntity, packet.slot, packet.itemStack);
            }
         }
      );
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
