package com.yuushya.modelling.gui.widget;

import com.yuushya.modelling.blockentity.transformData.ItemTransformType;
import com.yuushya.modelling.blockentity.transformData.TransformItemData;
import com.yuushya.modelling.gui.itemblock.ItemBlockScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public class ItemStackIconList extends ObjectSelectionList<ItemStackIconList.Entry> {
   protected final List<TransformItemData> transformDataList;
   protected final List<ItemStackIconList.Entry> chosen = new ArrayList<>();
   protected final ItemBlockScreen screen;
   private final int itemHeight;
   private final int itemWidth;

   public ItemStackIconList(
      Minecraft minecraft,
      int width,
      int height,
      int x,
      int y0,
      int itemWidth,
      int itemHeight,
      List<TransformItemData> transformDataList,
      ItemBlockScreen itemBlockScreen
   ) {
      super(minecraft, width, height, y0, itemHeight);
      this.setX(x);
      this.transformDataList = transformDataList;
      this.screen = itemBlockScreen;
      this.centerListVertically = false;
      this.itemWidth = itemWidth;
      this.itemHeight = itemHeight;
      this.updateRenderList();
   }

   public void updateRenderList() {
      this.clearEntries();

      for (int i = 0; i < this.transformDataList.size(); i++) {
         ItemStackIconList.Entry entry = new ItemStackIconList.Entry(this, i);
         this.addEntry(entry);
      }
   }

   public void addSlot() {
      if (this.getSelected() == null || !this.transformDataList.get(((ItemStackIconList.Entry)this.getSelected()).slot).itemStack.isEmpty()) {
         if (this.children().size() == this.transformDataList.size()) {
            ItemStackIconList.Entry entry = new ItemStackIconList.Entry(this, this.transformDataList.size());
            this.addEntry(entry);
            this.setSelected(entry);
         }
      }
   }

   public int getChosenOne() {
      return !this.chosen.isEmpty() ? this.chosen.getLast().slot : -1;
   }

   public void setSelected(@Nullable ItemStackIconList.Entry selected) {
      super.setSelected(selected);
      if (selected != null) {
         this.screen.setSlot(selected.slot);
      }
   }

   public void setSelectedSlot(int slot) {
      this.setSelected((ItemStackIconList.Entry)this.children().get(slot));
   }

   public int getRowWidth() {
      return this.itemWidth;
   }

   protected int scrollBarX() {
      return this.getX() + this.getWidth() - 4;
   }

   public class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<ItemStackIconList.Entry> {
      private final ItemStackIconList parent;
      private final int slot;
      private boolean chosen;
      private boolean animating;
      private long animStartMs;
      private static final long PHASE_MS = 80L;
      private static final long TOTAL_MS = 160L;
      private float cachedScaleX;
      private float cachedScaleY;
      private float cachedScaleZ;

      public Entry(ItemStackIconList parent, int slot) {
         Objects.requireNonNull(ItemStackIconList.this);
         super();
         this.chosen = false;
         this.animating = false;
         this.animStartMs = 0L;
         this.cachedScaleX = 1.0F;
         this.cachedScaleY = 1.0F;
         this.cachedScaleZ = 1.0F;
         this.parent = parent;
         this.slot = slot;
      }

      public TransformItemData getTransformData() {
         return this.parent.transformDataList.size() > this.slot ? this.parent.transformDataList.get(this.slot) : new TransformItemData();
      }

      public ItemStack updateRenderState() {
         return this.parent.transformDataList.size() > this.slot ? this.parent.transformDataList.get(this.slot).itemStack : Items.AIR.getDefaultInstance();
      }

      public boolean updateRenderShown() {
         return this.parent.transformDataList.size() <= this.slot || this.parent.transformDataList.get(this.slot).isShown;
      }

      private void startPopupAnimation() {
         TransformItemData td = this.getTransformData();
         this.cachedScaleX = td.scales.x();
         this.cachedScaleY = td.scales.y();
         this.cachedScaleZ = td.scales.z();
         this.animStartMs = System.currentTimeMillis();
         this.animating = true;
      }

      private void applyAnimationIfNeeded() {
         if (this.animating) {
            long elapsed = System.currentTimeMillis() - this.animStartMs;
            if (elapsed >= 160L) {
               ItemStackIconList.this.screen.updateTransformDataClient(ItemTransformType.SCALE_X, (double)this.cachedScaleX);
               ItemStackIconList.this.screen.updateTransformDataClient(ItemTransformType.SCALE_Y, (double)this.cachedScaleY);
               ItemStackIconList.this.screen.updateTransformDataClient(ItemTransformType.SCALE_Z, (double)this.cachedScaleZ);
               this.animating = false;
            } else {
               float scaleFactor;
               if (elapsed < 80L) {
                  float p = (float)elapsed / 80.0F;
                  scaleFactor = 1.0F + 0.1F * p;
               } else {
                  float p = (float)(elapsed - 80L) / 80.0F;
                  scaleFactor = 1.1F - 0.1F * p;
               }

               ItemStackIconList.this.screen.updateTransformDataClient(ItemTransformType.SCALE_X, (double)(this.cachedScaleX * scaleFactor));
               ItemStackIconList.this.screen.updateTransformDataClient(ItemTransformType.SCALE_Y, (double)(this.cachedScaleY * scaleFactor));
               ItemStackIconList.this.screen.updateTransformDataClient(ItemTransformType.SCALE_Z, (double)(this.cachedScaleZ * scaleFactor));
            }
         }
      }

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         ItemStackIconList.Entry previousSelected = (ItemStackIconList.Entry)this.parent.getSelected();
         if (previousSelected != this) {
            this.startPopupAnimation();
         }

         this.parent.setSelected(this);
         if (previousSelected == this) {
            if (this.chosen) {
               this.chosen = false;
               this.parent.chosen.remove(this);
            } else {
               this.chosen = true;
               this.parent.chosen.add(this);
            }
         }

         return true;
      }

      public Component getNarration() {
         return Component.translatable("narrator.select", new Object[]{this.slot});
      }

      public void extractContent(GuiGraphicsExtractor guiGraphics, int x, int y, boolean hovered, float v) {
         this.applyAnimationIfNeeded();
         ItemStack itemStack = this.updateRenderState();
         if (!itemStack.isEmpty()) {
            guiGraphics.item(
               itemStack, (int)(this.getX() + ItemStackIconList.this.itemWidth / 2.0F) - 8, (int)(this.getY() + ItemStackIconList.this.itemHeight / 2.0F) - 8
            );
         }

         Font font = Minecraft.getInstance().font;
         String indexStr = String.valueOf(this.slot);
         int textX = this.getX() + ItemStackIconList.this.itemWidth - font.width(indexStr) - 2;
         int textY = this.getY() + 2;
         guiGraphics.text(font, indexStr, textX, textY, 16777215, true);
         if (hovered || this == ItemStackIconList.this.getSelected()) {
            guiGraphics.fill(
               this.getX() - 1,
               this.getY() - 1,
               this.getX() + ItemStackIconList.this.itemWidth + 1,
               this.getY() + ItemStackIconList.this.itemHeight + 1,
               -2130706433
            );
         }
      }
   }
}
