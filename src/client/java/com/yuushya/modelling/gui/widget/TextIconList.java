package com.yuushya.modelling.gui.widget;

import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import com.yuushya.modelling.utils.DeprecatedMethod;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public class TextIconList extends ObjectSelectionList<TextIconList.Entry> {
   protected final List<TransformTextData> transformDataList;
   protected final List<TextIconList.Entry> chosen = new ArrayList<>();
   protected final TextBlockScreen screen;
   private final int itemHeight;
   private final int itemWidth;

   public TextIconList(
      Minecraft minecraft,
      int width,
      int height,
      int x,
      int y0,
      int itemWidth,
      int itemHeight,
      List<TransformTextData> transformDataList,
      TextBlockScreen textBlockScreen
   ) {
      super(minecraft, width, height, y0, itemHeight);
      this.setX(x);
      this.transformDataList = transformDataList;
      this.screen = textBlockScreen;
      this.centerListVertically = false;
      this.itemWidth = itemWidth;
      this.itemHeight = itemHeight;
      this.updateRenderList();
   }

   public void updateRenderList() {
      this.clearEntries();

      for (int i = 0; i < this.transformDataList.size(); i++) {
         TextIconList.Entry entry = new TextIconList.Entry(this, i);
         this.addEntry(entry);
      }
   }

   public void addSlot() {
      if (this.getSelected() == null || !this.transformDataList.get(((TextIconList.Entry)this.getSelected()).slot).textLines.isEmpty()) {
         if (this.children().size() == this.transformDataList.size()) {
            TextIconList.Entry entry = new TextIconList.Entry(this, this.transformDataList.size());
            this.addEntry(entry);
            this.setSelected(entry);
         }
      }
   }

   public int getChosenOne() {
      return !this.chosen.isEmpty() ? this.chosen.getLast().slot : -1;
   }

   public void setSelected(@Nullable TextIconList.Entry selected) {
      super.setSelected(selected);
      if (selected != null) {
         this.screen.setSlot(selected.slot);
      }
   }

   public void setSelectedSlot(int slot) {
      this.setSelected((TextIconList.Entry)this.children().get(slot));
   }

   public int getRowWidth() {
      return this.itemWidth;
   }

   protected int scrollBarX() {
      return this.getX() + this.getWidth() - 4;
   }

   public class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<TextIconList.Entry> {
      private final TextIconList parent;
      private final int slot;
      private boolean chosen;

      public Entry(TextIconList parent, int slot) {
         Objects.requireNonNull(TextIconList.this);
         super();
         this.chosen = false;
         this.parent = parent;
         this.slot = slot;
      }

      public TransformTextData getTransformData() {
         return this.parent.transformDataList.size() > this.slot ? this.parent.transformDataList.get(this.slot) : new TransformTextData();
      }

      public List<String> updateRenderTextLines() {
         return (List<String>)(this.parent.transformDataList.size() > this.slot ? this.parent.transformDataList.get(this.slot).textLines : new ArrayList<>());
      }

      public boolean updateRenderShown() {
         return this.parent.transformDataList.size() <= this.slot || this.parent.transformDataList.get(this.slot).isShown;
      }

      public void extractContent(GuiGraphicsExtractor guiGraphics, int x, int y, boolean hovered, float v) {
         List<String> textLines = this.updateRenderTextLines();
         Font font = Minecraft.getInstance().font;
         String previewText = "[Empty]";
         if (!textLines.isEmpty()) {
            try {
               ClientLevel level = Minecraft.getInstance().level;
               if (level != null) {
                  Component component = DeprecatedMethod.fromJson(textLines.getFirst(), level.registryAccess());
                  if (component != null) {
                     previewText = component.getString();
                  }
               }
            } catch (Exception var13) {
               previewText = textLines.getFirst();
            }
         }

         if (previewText.length() > 6) {
            previewText = previewText.substring(0, 6) + "...";
         }

         guiGraphics.text(font, previewText, this.getX() + 2, this.getY() + this.parent.itemHeight / 2 - 9 / 2, -1);
         String indexStr = String.valueOf(this.slot);
         int textX = this.getX() + this.parent.itemWidth - font.width(indexStr) - 2;
         int textY = this.getY() + 2;
         guiGraphics.text(font, indexStr, textX, textY, -1);
         String lineCountStr = "(" + textLines.size() + ")";
         guiGraphics.text(font, lineCountStr, this.getX() + 2, this.getY() + this.parent.itemHeight - 9 - 2, -5592406);
         if (hovered || this == TextIconList.this.getSelected()) {
            guiGraphics.fill(this.getX() - 1, this.getY() - 1, this.getX() + this.parent.itemWidth + 1, this.getY() + this.parent.itemHeight + 1, -2130706433);
         }

         if (this.chosen) {
            guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.parent.itemWidth, this.getY() + this.parent.itemHeight, 1608014895);
         }

         if (this.updateRenderShown()) {
            guiGraphics.fill(this.getX(), this.getY(), this.getX() + 3, this.getY() + this.parent.itemHeight, -2147418368);
         }
      }

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         TextIconList.Entry previousSelected = (TextIconList.Entry)this.parent.getSelected();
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
   }
}
