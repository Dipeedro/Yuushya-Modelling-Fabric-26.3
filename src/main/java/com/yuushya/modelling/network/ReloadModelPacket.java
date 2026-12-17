package com.yuushya.modelling.network;

import com.yuushya.modelling.command.ReloadModelCommand;
import com.yuushya.modelling.fabric.YuushyaRegistryLoad;
import com.yuushya.modelling.gui.engrave.EngraveBlockResultLoader;
import com.yuushya.modelling.gui.engrave.EngraveItemResultLoader;
import com.yuushya.modelling.gui.engrave.EngraveTextResultLoader;
import net.minecraft.world.level.Level;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ReloadModelPacket(ReloadModelCommand.ReloadType reloadType) implements CustomPacketPayload {
   public static final Identifier RELOAD_MODEL_PACKET_ID = Identifier.fromNamespaceAndPath("yuushya_modelling", "reload_model_packet");
   public static final Type<ReloadModelPacket> TYPE = new Type(RELOAD_MODEL_PACKET_ID);
   public static final StreamCodec<FriendlyByteBuf, ReloadModelPacket> STREAM_CODEC = StreamCodec.composite(
      YuushyaCodecs.enumCodec(ReloadModelCommand.ReloadType.class), ReloadModelPacket::reloadType, ReloadModelPacket::new
   );

   public static void handler(ReloadModelPacket packet, PayloadContext ctx) {
      ctx.enqueueWork(() -> {
         if (ctx.player().level() instanceof Level client) {
            switch (packet.reloadType) {
               case BLOCKS:
                  EngraveBlockResultLoader.SHOWBLOCK_ITEM_MAP.clear();
                  EngraveBlockResultLoader.load(client.registryAccess());
                  break;
               case ITEMS:
                  EngraveItemResultLoader.ITEMBLOCK_ITEM_MAP.clear();
                  EngraveItemResultLoader.load(client.registryAccess());
                  break;
               case TEXTS:
                  EngraveTextResultLoader.TEXTBLOCK_ITEM_MAP.clear();
                  EngraveTextResultLoader.load(client.registryAccess());
                  break;
               case ALL:
                  YuushyaRegistryLoad.load(client.registryAccess());
            }
         }
      });
   }

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
