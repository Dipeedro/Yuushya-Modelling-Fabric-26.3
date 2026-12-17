package com.yuushya.modelling.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.yuushya.modelling.network.ReloadModelPacket;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ReloadModelCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)Commands.literal("yuushya_reload_model")
            .then(
               ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("reload")
                           .then(Commands.literal("blocks").executes(context -> {
                              ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
                              if (player == null) {
                                 return 0;
                              } else {
                                 ServerPlayNetworking.send(player, new ReloadModelPacket(ReloadModelCommand.ReloadType.BLOCKS));
                                 player.sendSystemMessage(Component.translatable("command.yuushya_modelling.reload_succeed"));
                                 return 1;
                              }
                           })))
                        .then(Commands.literal("items").executes(context -> {
                           ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
                           if (player == null) {
                              return 0;
                           } else {
                              ServerPlayNetworking.send(player, new ReloadModelPacket(ReloadModelCommand.ReloadType.ITEMS));
                              player.sendSystemMessage(Component.translatable("command.yuushya_modelling.reload_succeed"));
                              return 1;
                           }
                        })))
                     .then(Commands.literal("texts").executes(context -> {
                        ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
                        if (player == null) {
                           return 0;
                        } else {
                           ServerPlayNetworking.send(player, new ReloadModelPacket(ReloadModelCommand.ReloadType.TEXTS));
                           player.sendSystemMessage(Component.translatable("command.yuushya_modelling.reload_succeed"));
                           return 1;
                        }
                     })))
                  .then(Commands.literal("all").executes(context -> {
                     ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
                     if (player == null) {
                        return 0;
                     } else {
                        ServerPlayNetworking.send(player, new ReloadModelPacket(ReloadModelCommand.ReloadType.ALL));
                        player.sendSystemMessage(Component.translatable("command.yuushya_modelling.reload_succeed"));
                        return 1;
                     }
                  }))
            )
      );
   }

   public static enum ReloadType {
      BLOCKS,
      ITEMS,
      TEXTS,
      ALL;
   }
}
