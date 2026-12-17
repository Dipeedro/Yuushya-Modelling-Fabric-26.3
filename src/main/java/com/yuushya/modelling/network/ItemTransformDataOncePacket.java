package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.itemblock.ItemBlock;
import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import com.yuushya.modelling.blockentity.transformData.ItemTransformType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import com.yuushya.modelling.fabric.YuushyaClientHooks;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ItemTransformDataOncePacket(BlockPos blockPos, ItemTransformType transformType, int slot, double number) implements CustomPacketPayload {
   public static final Identifier ITEM_TRANSFORM_DATA_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "item_transform_data_packet");
   public static final Type<ItemTransformDataOncePacket> TYPE = new Type(ITEM_TRANSFORM_DATA_PACKET_ID);
   public static final StreamCodec<FriendlyByteBuf, ItemTransformDataOncePacket> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      ItemTransformDataOncePacket::blockPos,
      YuushyaCodecs.enumCodec(ItemTransformType.class),
      ItemTransformDataOncePacket::transformType,
      ByteBufCodecs.VAR_INT,
      ItemTransformDataOncePacket::slot,
      ByteBufCodecs.DOUBLE,
      ItemTransformDataOncePacket::number,
      ItemTransformDataOncePacket::new
   );

   public static void sendToServerSideSuccess(BlockPos blockPos) {
      sendToServerSide(blockPos, 0, ItemTransformType.SUCCESS, 0.0);
   }

   public static void sendToServerSide(BlockPos blockPos, int slot, ItemTransformType type, double number) {
      YuushyaClientHooks.sendToServer(new ItemTransformDataOncePacket(blockPos, type, slot, number));
   }

   public static void handler(ItemTransformDataOncePacket packet, PayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            if (ctx.player().level() instanceof ServerLevel serverLevel
               && serverLevel.hasChunkAt(packet.blockPos)
               && serverLevel.getBlockState(packet.blockPos).getBlock() instanceof ItemBlock) {
               if (!(serverLevel.getBlockEntity(packet.blockPos) instanceof ItemBlockEntity itemBlockEntity)) {
                  return;
               }

               packet.transformType.modify(itemBlockEntity, packet.slot, packet.number);
            }
         }
      );
   }

   @NotNull
   public Type<ItemTransformDataOncePacket> type() {
      return TYPE;
   }
}
