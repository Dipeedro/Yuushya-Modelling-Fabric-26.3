package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.textblock.TextBlock;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntity;
import com.yuushya.modelling.blockentity.transformData.TextTransformType;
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

public record TextTransformDataOncePacket(BlockPos blockPos, TextTransformType transformType, int slot, double number) implements CustomPacketPayload {
   public static final Identifier TEXT_TRANSFORM_DATA_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "text_transform_data_packet");
   public static final Type<TextTransformDataOncePacket> TYPE = new Type(TEXT_TRANSFORM_DATA_PACKET_ID);
   public static final StreamCodec<FriendlyByteBuf, TextTransformDataOncePacket> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      TextTransformDataOncePacket::blockPos,
      YuushyaCodecs.enumCodec(TextTransformType.class),
      TextTransformDataOncePacket::transformType,
      ByteBufCodecs.VAR_INT,
      TextTransformDataOncePacket::slot,
      ByteBufCodecs.DOUBLE,
      TextTransformDataOncePacket::number,
      TextTransformDataOncePacket::new
   );

   public static void sendToServerSideSuccess(BlockPos blockPos) {
      sendToServerSide(blockPos, 0, TextTransformType.SUCCESS, 0.0);
   }

   public static void sendToServerSide(BlockPos blockPos, int slot, TextTransformType type, double number) {
      YuushyaClientHooks.sendToServer(new TextTransformDataOncePacket(blockPos, type, slot, number));
   }

   public static void handler(TextTransformDataOncePacket packet, PayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            if (ctx.player().level() instanceof ServerLevel serverLevel
               && serverLevel.hasChunkAt(packet.blockPos)
               && serverLevel.getBlockState(packet.blockPos).getBlock() instanceof TextBlock) {
               if (!(serverLevel.getBlockEntity(packet.blockPos) instanceof TextBlockEntity textBlockEntity)) {
                  return;
               }

               packet.transformType.modify(textBlockEntity, packet.slot, packet.number);
            }
         }
      );
   }

   @NotNull
   public Type<TextTransformDataOncePacket> type() {
      return TYPE;
   }
}
