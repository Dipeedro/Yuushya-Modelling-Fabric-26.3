package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.showblock.ShowBlock;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntity;
import com.yuushya.modelling.blockentity.transformData.TransformType;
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

public record TransformDataOncePacket(BlockPos blockPos, TransformType transformType, int slot, double number) implements CustomPacketPayload {
   public static final Identifier TRANSFORM_DATA_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "transform_data_packet");
   public static final Type<TransformDataOncePacket> TYPE = new Type(TRANSFORM_DATA_PACKET_ID);
   public static final StreamCodec<FriendlyByteBuf, TransformDataOncePacket> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      TransformDataOncePacket::blockPos,
      YuushyaCodecs.enumCodec(TransformType.class),
      TransformDataOncePacket::transformType,
      ByteBufCodecs.VAR_INT,
      TransformDataOncePacket::slot,
      ByteBufCodecs.DOUBLE,
      TransformDataOncePacket::number,
      TransformDataOncePacket::new
   );

   public static void handler(TransformDataOncePacket packet, PayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            if (ctx.player().level() instanceof ServerLevel serverLevel
               && serverLevel.hasChunkAt(packet.blockPos)
               && serverLevel.getBlockState(packet.blockPos).getBlock() instanceof ShowBlock) {
               if (!(serverLevel.getBlockEntity(packet.blockPos) instanceof ShowBlockEntity showBlockEntity)) {
                  return;
               }

               packet.transformType.modify(showBlockEntity, packet.slot, packet.number);
            }
         }
      );
   }

   public static void sendToServerSideSuccess(BlockPos blockPos) {
      sendToServerSide(blockPos, 0, TransformType.SUCCESS, 0.0);
   }

   public static void sendToServerSide(BlockPos blockPos, int slot, TransformType type, double number) {
      YuushyaClientHooks.sendToServer(new TransformDataOncePacket(blockPos, type, slot, number));
   }

   @NotNull
   public Type<TransformDataOncePacket> type() {
      return TYPE;
   }
}
