package com.yuushya.modelling.gui;

import com.yuushya.modelling.gui.engrave.IEngraveResult;
import com.yuushya.modelling.utils.YuushyaBlit;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public abstract class AbstractEngraveScreen<T extends AbstractEngraveMenu> extends AbstractContainerScreen<T> {
   private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller");
   private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
   private static final Identifier RECIPE_SELECTED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
   private static final Identifier RECIPE_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");
   private static final Identifier RECIPE_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
   private static final Identifier BG_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
   private static final int SCROLLER_WIDTH = 12;
   private static final int SCROLLER_HEIGHT = 15;
   private static final int RECIPES_COLUMNS = 4;
   private static final int RECIPES_ROWS = 3;
   private static final int RECIPES_IMAGE_SIZE_WIDTH = 16;
   private static final int RECIPES_IMAGE_SIZE_HEIGHT = 18;
   private static final int SCROLLER_FULL_HEIGHT = 54;
   private static final int RECIPES_X = 52;
   private static final int RECIPES_Y = 14;
   private float scrollOffs;
   private boolean scrolling;
   private int startIndex;
   private boolean displayRecipes;

   public AbstractEngraveScreen(T menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      menu.registerUpdateListener(this::containerChanged);
      this.titleLabelY--;
   }

   public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      int i = this.leftPos;
      int j = this.topPos;
      YuushyaBlit.blit(guiGraphics, BG_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
      int k = (int)(41.0F * this.scrollOffs);
      Identifier texture = this.isScrollBarActive() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
      YuushyaBlit.blitSprite(guiGraphics, texture, i + 119, j + 15 + k, 12, 15);
      int l = this.leftPos + 52;
      int m = this.topPos + 14;
      int n = this.startIndex + 12;
      this.renderButtons(guiGraphics, mouseX, mouseY, l, m, n);
      this.renderRecipes(guiGraphics, l, m, n);
   }

   private void renderButtons(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, int x, int y, int lastVisibleElementIndex) {
      for (int i = this.startIndex; i < lastVisibleElementIndex && i < ((AbstractEngraveMenu)this.menu).getNumRecipes(); i++) {
         int j = i - this.startIndex;
         int k = x + j % 4 * 16;
         int l = j / 4;
         int m = y + l * 18 + 2;
         Identifier Identifier = i == ((AbstractEngraveMenu)this.menu).getSelectedRecipeIndex()
            ? RECIPE_SELECTED_SPRITE
            : (mouseX >= k && mouseY >= m && mouseX < k + 16 && mouseY < m + 18 ? RECIPE_HIGHLIGHTED_SPRITE : RECIPE_SPRITE);
         YuushyaBlit.blitSprite(guiGraphics, Identifier, k, m - 1, 16, 18);
      }
   }

   private void renderRecipes(GuiGraphicsExtractor guiGraphics, int x, int y, int startIndex) {
      List<IEngraveResult> list = ((AbstractEngraveMenu)this.menu).getRecipes();

      for (int i = this.startIndex; i < startIndex && i < ((AbstractEngraveMenu)this.menu).getNumRecipes(); i++) {
         int j = i - this.startIndex;
         int k = x + j % 4 * 16;
         int l = j / 4;
         int m = y + l * 18 + 2;
         guiGraphics.item(list.get(i).getResultItem(), k, m);
      }
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      this.scrolling = false;
      double mouseX = event.x();
      double mouseY = event.y();
      if (this.displayRecipes) {
         int i = this.leftPos + 52;
         int j = this.topPos + 14;
         int k = this.startIndex + 12;

         for (int l = this.startIndex; l < k; l++) {
            int m = l - this.startIndex;
            double d = mouseX - (i + m % 4 * 16);
            double e = mouseY - (j + m / 4 * 18);
            if (d >= 0.0 && e >= 0.0 && d < 16.0 && e < 18.0 && ((AbstractEngraveMenu)this.menu).clickMenuButton(this.minecraft.player, l)) {
               Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
               this.minecraft.gameMode.handleInventoryButtonClick(((AbstractEngraveMenu)this.menu).containerId, l);
               return true;
            }
         }

         i = this.leftPos + 119;
         j = this.topPos + 9;
         if (mouseX >= i && mouseX < i + 12 && mouseY >= j && mouseY < j + 54) {
            this.scrolling = true;
         }
      }

      return super.mouseClicked(event, doubleClick);
   }

   public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
      if (this.scrolling && this.isScrollBarActive()) {
         int i = this.topPos + 14;
         int j = i + 54;
         this.scrollOffs = ((float)event.y() - i - 7.5F) / (j - i - 15.0F);
         this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
         this.startIndex = (int)(this.scrollOffs * this.getOffscreenRows() + 0.5) * 4;
         return true;
      } else {
         return super.mouseDragged(event, dx, dy);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.isScrollBarActive()) {
         int i = this.getOffscreenRows();
         float f = (float)scrollY / i;
         this.scrollOffs = Mth.clamp(this.scrollOffs - f, 0.0F, 1.0F);
         this.startIndex = (int)(this.scrollOffs * i + 0.5) * 4;
      }

      return true;
   }

   private boolean isScrollBarActive() {
      return this.displayRecipes && ((AbstractEngraveMenu)this.menu).getNumRecipes() > 12;
   }

   protected int getOffscreenRows() {
      return (((AbstractEngraveMenu)this.menu).getNumRecipes() + 4 - 1) / 4 - 3;
   }

   private void containerChanged() {
      this.displayRecipes = ((AbstractEngraveMenu)this.menu).hasInputItem();
      if (!this.displayRecipes) {
         this.scrollOffs = 0.0F;
         this.startIndex = 0;
      }
   }
}
