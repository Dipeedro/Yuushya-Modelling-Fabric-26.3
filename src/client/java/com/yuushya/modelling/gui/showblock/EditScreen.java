package com.yuushya.modelling.gui.showblock;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class EditScreen extends Screen {
   private final Component editBoxLabel;
   private final Consumer<String> callback;
   private final Predicate<String> isValidText;
   private final Screen lastScreen;
   private Button selectButton;
   private EditBox editBox;

   public EditScreen(Screen lastScreen, Component title, Component editBoxLabel, Consumer<String> callback, Predicate<String> isValidText) {
      super(title);
      this.lastScreen = lastScreen;
      this.editBoxLabel = editBoxLabel;
      this.isValidText = isValidText;
      this.callback = callback;
   }

   public boolean keyPressed(KeyEvent event) {
      int keyCode = event.key();
      if (!this.selectButton.active || this.getFocused() != this.editBox || keyCode != 257 && keyCode != 335) {
         return super.keyPressed(event);
      } else {
         this.onSelect();
         return true;
      }
   }

   protected void init() {
      this.editBox = new EditBox(this.font, this.width / 2 - 100, 116, 200, 20, this.editBoxLabel);
      this.editBox.setMaxLength(128);
      this.editBox.setResponder(string -> this.updateSelectButtonStatus());
      this.addWidget(this.editBox);
      this.selectButton = (Button)this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, button -> this.onSelect()).bounds(this.width / 2 - 100, this.height / 4 + 96 + 12, 200, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, button -> this.callback.accept(null))
            .bounds(this.width / 2 - 100, this.height / 4 + 120 + 12, 200, 20)
            .build()
      );
      this.updateSelectButtonStatus();
   }

   protected void setInitialFocus() {
      this.setInitialFocus(this.editBox);
   }

   public void resize(int width, int height) {
      String string = this.editBox.getValue();
      this.init(width, height);
      this.editBox.setValue(string);
   }

   private void onSelect() {
      this.callback.accept(this.editBox.getValue());
   }

   public void onClose() {
      this.minecraft.gui.setScreen(this.lastScreen);
   }

   public void removed() {
   }

   private void updateSelectButtonStatus() {
      this.selectButton.active = this.isValidText.test(this.editBox.getValue());
   }

   public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
      guiGraphics.centeredText(this.font, this.title, this.width / 2, 20, 16777215);
      guiGraphics.text(this.font, this.editBoxLabel, this.width / 2 - 100 + 1, 100, 10526880);
      this.editBox.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
   }
}
