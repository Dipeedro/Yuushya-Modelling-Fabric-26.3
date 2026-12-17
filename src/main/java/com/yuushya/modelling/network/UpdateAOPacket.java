package com.yuushya.modelling.network;

import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record UpdateAOPacket(boolean enableAO, boolean fullBlock, boolean enableSpecialRender, BlockPos blockPos) implements CustomPacketPayload {
   public static final StreamCodec<FriendlyByteBuf, UpdateAOPacket> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.BOOL,
      UpdateAOPacket::enableAO,
      ByteBufCodecs.BOOL,
      UpdateAOPacket::fullBlock,
      ByteBufCodecs.BOOL,
      UpdateAOPacket::enableSpecialRender,
      BlockPos.STREAM_CODEC,
      UpdateAOPacket::blockPos,
      UpdateAOPacket::new
   );
   public static final Type<UpdateAOPacket> TYPE = new Type(Identifier.fromNamespaceAndPath("yuushya_modelling", "diable_ao_packet"));

   public static void handler(UpdateAOPacket packet, PayloadContext ctx) {
      ctx.enqueueWork(
         () -> {
            Level level = ctx.player().level();
            if (level instanceof ServerLevel serverLevel) {
               BlockEntity blockEntity = serverLevel.getBlockEntity(packet.blockPos);
               if (blockEntity instanceof ItemBlockEntity) {
                  level.setBlockAndUpdate(
                     blockEntity.getBlockPos(),
                     (BlockState)((BlockState)((BlockState)blockEntity.getBlockState().setValue(AbstractTransformBlock.ENABLE_AO, packet.enableAO))
                           .setValue(AbstractTransformBlock.FULL_BLOCK, packet.fullBlock))
                        .setValue(AbstractTransformBlock.ENABLE_SPECIAL_RENDER, packet.enableSpecialRender)
                  );
               }
            }
         }
      );
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
