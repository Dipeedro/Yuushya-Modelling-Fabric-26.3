package com.yuushya.modelling.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Ponte main -> client (substitui as chamadas diretas a ClientMethod /
 * ClientPacketDistributor do NeoForge). Preenchida pelo entrypoint cliente;
 * no servidor dedicado fica null e as chamadas viram no-op.
 */
public final class YuushyaClientHooks {
   public interface Hooks {
      void openGuiScreen(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack);
      void pickColor(Level level, ItemStack handItemStack);
      void setClipboard(String text);
      void sendToServer(CustomPacketPayload payload);
      default void onBlockEntityRemoved(net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
      }
   }

   @Nullable
   public static Hooks hooks;

   private YuushyaClientHooks() {
   }

   public static void openGuiScreen(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      if (hooks != null) hooks.openGuiScreen(player, blockState, level, blockPos, handItemStack);
   }

   public static void pickColor(Level level, ItemStack handItemStack) {
      if (hooks != null) hooks.pickColor(level, handItemStack);
   }

   public static void setClipboard(String text) {
      if (hooks != null) hooks.setClipboard(text);
   }

   public static void sendToServer(CustomPacketPayload payload) {
      if (hooks != null) hooks.sendToServer(payload);
   }

   public static void onBlockEntityRemoved(net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
      if (hooks != null) hooks.onBlockEntityRemoved(blockEntity);
   }
}
