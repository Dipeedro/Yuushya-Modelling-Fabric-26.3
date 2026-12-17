package com.yuushya.modelling.gui.widget;

import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FontDescription.Resource;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class FontList extends ObjectSelectionList<FontList.Entry> {
   protected final List<Identifier> fontList;
   private final TextBlockScreen parentScreen;
   private int itemHeight;
   private int itemWidth;

   public FontList(Minecraft minecraft, TextBlockScreen textBlockScreen, int width, int height, int x, int y0, int itemHeight) {
      super(minecraft, width, height, y0, itemHeight);
      this.setX(x);
      this.parentScreen = textBlockScreen;
      this.fontList = new ArrayList<>();
      this.centerListVertically = false;
      this.itemWidth = width;
      this.itemHeight = itemHeight;
   }

   public void updateRenderList(List<Identifier> fonts) {
      this.fontList.clear();
      this.fontList.addAll(fonts);
      this.clearEntries();

      for (int i = 0; i < this.fontList.size(); i++) {
         FontList.Entry entry = new FontList.Entry(this, i);
         this.addEntry(entry);
      }
   }

   public Identifier getSelectedFont() {
      FontList.Entry selected = (FontList.Entry)this.getSelected();
      return selected != null && selected.slot < this.fontList.size() ? this.fontList.get(selected.slot) : Minecraft.DEFAULT_FONT;
   }

   public void setSelectedSlot(int slot) {
      if (slot >= 0 && slot < this.children().size()) {
         this.setSelected((FontList.Entry)this.children().get(slot));
      }
   }

   public void setSelected(@Nullable FontList.Entry selected) {
      super.setSelected(selected);
   }

   public int getRowWidth() {
      return this.itemWidth;
   }

   public int getRowLeft() {
      return this.getX() + 4;
   }

   protected int scrollBarX() {
      return this.getX() + this.getWidth() - 4;
   }

   public class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<FontList.Entry> {
      private final FontList parent;
      private final int slot;
      private final Minecraft minecraft;

      public Entry(FontList parent, int slot) {
         Objects.requireNonNull(FontList.this);
         super();
         this.parent = parent;
         this.minecraft = parent.minecraft;
         this.slot = slot;
      }

      public Identifier getFont() {
         return this.parent.fontList.size() > this.slot ? this.parent.fontList.get(this.slot) : null;
      }

      public void extractContent(GuiGraphicsExtractor guiGraphics, int x, int y, boolean hovered, float v) {
         Identifier fontLoc = this.getFont();
         Font font = Minecraft.getInstance().font;
         Resource resource = new Resource(fontLoc);
         MutableComponent mutableComponent = Component.literal(fontLoc.toString()).withStyle(Style.EMPTY.withFont(resource));
         int textY = this.getY() + (FontList.this.itemHeight - 9) / 2;
         guiGraphics.text(font, mutableComponent, this.getX(), textY, -1, true);
         if (!hovered && this == FontList.this.getSelected()) {
         }
      }

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         this.parent.setSelected(this);
         this.parent.parentScreen.textEditBox.setFontTextStyle();
         return true;
      }

      public Component getNarration() {
         return Component.empty();
      }
   }
}
