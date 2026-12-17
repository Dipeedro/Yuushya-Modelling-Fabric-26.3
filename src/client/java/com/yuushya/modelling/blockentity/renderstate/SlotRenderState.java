package com.yuushya.modelling.blockentity.renderstate;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.jspecify.annotations.Nullable;

public class SlotRenderState {
   public @Nullable ItemStackRenderState itemState;
   public @Nullable BlockModelRenderState blockState;
   public boolean isBlock;

   public static SlotRenderState ofItem(ItemStackRenderState itemState) {
      SlotRenderState state = new SlotRenderState();
      state.itemState = itemState;
      state.isBlock = false;
      return state;
   }

   public static SlotRenderState ofBlock(BlockModelRenderState blockState) {
      SlotRenderState state = new SlotRenderState();
      state.blockState = blockState;
      state.isBlock = true;
      return state;
   }

   public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, int overlayCoords, int outlineColor) {
      if (this.isBlock && this.blockState != null) {
         this.blockState.submit(poseStack, collector, lightCoords, overlayCoords, outlineColor);
      } else if (this.itemState != null) {
         this.itemState.submit(poseStack, collector, lightCoords, overlayCoords, outlineColor);
      }
   }
}
