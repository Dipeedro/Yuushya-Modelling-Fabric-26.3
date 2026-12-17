package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.textblock.TextBlock;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntity;
import com.yuushya.modelling.blockentity.transformData.TextTransformType;
import java.util.List;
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

public record TextLinesPacket(BlockPos blockPos, int slot, List<String> textLines) implements CustomPacketPayload {
   public static final Identifier TEXT_LINES_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "text_lines_packet");
   public static final Type<TextLinesPacket> TYPE = new Type(TEXT_LINES_PACKET_ID);
   public static final StreamCodec<FriendlyByteBuf, TextLinesPacket> STREAM_CODEC = StreamCodec.composite(
      BlockPos.STREAM_CODEC,
      TextLinesPacket::blockPos,
      ByteBufCodecs.VAR_INT,
      TextLinesPacket::slot,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
      TextLinesPacket::textLines,
      TextLinesPacket::new
   );

   public static void sendToServerSide(BlockPos blockPos, int slot, List<String> textLines) {
      YuushyaClientHooks.sendToServer(new TextLinesPacket(blockPos, slot, textLines));
   }

   public static void handler(TextLinesPacket packet, PayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            if (ctx.player().level() instanceof ServerLevel serverLevel
               && serverLevel.hasChunkAt(packet.blockPos)
               && serverLevel.getBlockState(packet.blockPos).getBlock() instanceof TextBlock) {
               if (!(serverLevel.getBlockEntity(packet.blockPos) instanceof TextBlockEntity textBlockEntity)) {
                  return;
               }

               TextTransformType.TEXT_LINES.modify(textBlockEntity, packet.slot, packet.textLines);
            }
         }
      );
   }

   @NotNull
   public Type<TextLinesPacket> type() {
      return TYPE;
   }
}
