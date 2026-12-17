package com.yuushya.modelling.utils;

import com.yuushya.modelling.blockentity.itemblock.ItemBlockEntity;
import com.yuushya.modelling.blockentity.showblock.ShowBlockEntity;
import com.yuushya.modelling.blockentity.textblock.TextBlockEntity;
import com.yuushya.modelling.gui.itemblock.ItemBlockScreen;
import com.yuushya.modelling.gui.showblock.ShowBlockScreen;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import com.yuushya.modelling.item.showblocktool.GetBlockStateItem;
import com.yuushya.modelling.network.PickColorPacket;
import com.yuushya.modelling.registries.DataComponentRegistry;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class ClientMethod {
   public static final Path ITEM_PATH = Minecraft.getInstance().gameDirectory.toPath().resolve("modellings").resolve("items");
   public static final Path BLOCK_PATH = Minecraft.getInstance().gameDirectory.toPath().resolve("modellings").resolve("blocks");
   public static final Path TEXT_PATH = Minecraft.getInstance().gameDirectory.toPath().resolve("modellings").resolve("texts");

   public static void openGuiScreen(Player player, BlockState blockState, Level level, BlockPos blockPos, ItemStack handItemStack) {
      ItemStack newItemStack = player.getItemInHand(InteractionHand.OFF_HAND);
      BlockEntity blockEntity = level.getBlockEntity(blockPos);
      BlockState newBlockState = null;
      if (newItemStack.getItem() instanceof GetBlockStateItem) {
         newBlockState = (BlockState)newItemStack.getOrDefault((DataComponentType)DataComponentRegistry.BLOCKSTATE, Blocks.AIR.defaultBlockState());
      } else if (newItemStack.getItem() instanceof BlockItem item) {
         newBlockState = item.getBlock().defaultBlockState();
      }

      if (!newItemStack.isEmpty()) {
         newItemStack = newItemStack.copy();
      }

      if (blockEntity instanceof ShowBlockEntity showBlockEntity) {
         Minecraft.getInstance().gui.setScreen(new ShowBlockScreen(showBlockEntity, newBlockState));
      } else if (blockEntity instanceof ItemBlockEntity itemBlockEntity) {
         Minecraft.getInstance().gui.setScreen(new ItemBlockScreen(itemBlockEntity, newItemStack));
      } else if (blockEntity instanceof TextBlockEntity textBlockEntity) {
         List<String> newTextLines = new ArrayList<>();
         Minecraft.getInstance().gui.setScreen(new TextBlockScreen(textBlockEntity, newTextLines));
      }
   }

   public static String getClipboard() {
      Minecraft mc = Minecraft.getInstance();
      return TextFieldHelper.getClipboardContents(mc);
   }

   public static void setClipboard(String clipboardValue) {
      Minecraft mc = Minecraft.getInstance();
      TextFieldHelper.setClipboardContents(mc, clipboardValue);
   }

   public static void pickColor(Level level, ItemStack handItemStack) {
      // Use the center color sampled after the level render (CenterColorSampler).
      // Reading pixels at click time samples the white crosshair; reading during
      // HUD extract samples the previous frame's back buffer (black/flicker).
      int color = com.yuushya.modelling.gui.CenterColorSampler.getLiveColor();
      if (color < 0) {
         return;
      }
      ClientPlayNetworking.send(new PickColorPacket(color));
      setClipboard(String.format("#%06X", color & 0xFFFFFF));
   }
}
