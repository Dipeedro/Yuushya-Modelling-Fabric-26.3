package com.yuushya.modelling.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class YuushyaModellingNetwork {
   public static final String VERSION = "1.0";

   public static void register() {
      PayloadTypeRegistry.serverboundPlay().register(TransformDataOncePacket.TYPE, TransformDataOncePacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(ItemTransformDataOncePacket.TYPE, ItemTransformDataOncePacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(TextTransformDataOncePacket.TYPE, TextTransformDataOncePacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(TextLinesPacket.TYPE, TextLinesPacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(TransformDataListPacket.TYPE, TransformDataListPacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(ItemStackPacket.TYPE, ItemStackPacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(UpdateAOPacket.TYPE, UpdateAOPacket.STREAM_CODEC);
      PayloadTypeRegistry.serverboundPlay().register(PickColorPacket.TYPE, PickColorPacket.STREAM_CODEC);
      PayloadTypeRegistry.clientboundPlay().register(ReloadModelPacket.TYPE, ReloadModelPacket.STREAM_CODEC);

      ServerPlayNetworking.registerGlobalReceiver(
         TransformDataOncePacket.TYPE,
         (payload, context) -> TransformDataOncePacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         ItemTransformDataOncePacket.TYPE,
         (payload, context) -> ItemTransformDataOncePacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         TextTransformDataOncePacket.TYPE,
         (payload, context) -> TextTransformDataOncePacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         TextLinesPacket.TYPE,
         (payload, context) -> TextLinesPacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         TransformDataListPacket.TYPE,
         (payload, context) -> TransformDataListPacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         ItemStackPacket.TYPE,
         (payload, context) -> ItemStackPacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         UpdateAOPacket.TYPE,
         (payload, context) -> UpdateAOPacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
      ServerPlayNetworking.registerGlobalReceiver(
         PickColorPacket.TYPE,
         (payload, context) -> PickColorPacket.handler(payload, new PayloadContext(context.player(), context.server()::execute))
      );
   }
}
