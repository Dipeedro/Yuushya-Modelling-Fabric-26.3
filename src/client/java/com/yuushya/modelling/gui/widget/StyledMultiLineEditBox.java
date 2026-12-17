package com.yuushya.modelling.gui.widget;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.IMEPreeditOverlay;
import net.minecraft.client.gui.components.TextCursorUtils;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

public class StyledMultiLineEditBox extends AbstractTextAreaWidget {
   private static final int CURSOR_COLOR = -3092272;
   private static final int PLACEHOLDER_TEXT_COLOR = -857677600;
   private static final int TEXT_COLOR = -2039584;
   private final Font font;
   private final Component placeholder;
   private final StyledMultilineTextField textField;
   private final int textColor;
   private final boolean textShadow;
   private final int cursorColor;
   private @Nullable IMEPreeditOverlay preeditOverlay;
   private final CycleButton<Boolean> boldButton;
   private final CycleButton<Boolean> italicButton;
   private final CycleButton<Boolean> underlineButton;
   private final CycleButton<Boolean> strikethroughButton;
   private final CycleButton<Boolean> obfuscatedButton;
   private final ColorWidget colorWidget;
   private final FontList fontList;
   private final TextBlockScreen textBlockScreen;
   private long focusedTime = Util.getMillis();

   public StyledMultiLineEditBox(Font font, int x, int y, int width, int height, Component placeholder, Component message, TextBlockScreen textBlockScreen) {
      this(font, x, y, width, height, placeholder, message, -2039584, true, -3092272, true, true, textBlockScreen);
   }

   private StyledMultiLineEditBox(
      Font font,
      int x,
      int y,
      int width,
      int height,
      Component placeholder,
      Component narration,
      int textColor,
      boolean textShadow,
      int cursorColor,
      boolean showBackground,
      boolean showDecorations,
      TextBlockScreen textBlockScreen
   ) {
      super(x, y, width, height, narration, AbstractScrollArea.defaultSettings(4), showBackground, showDecorations);
      this.font = font;
      this.placeholder = placeholder;
      this.textShadow = textShadow;
      this.textColor = textColor;
      this.cursorColor = cursorColor;
      this.textField = new StyledMultilineTextField(font, width - this.totalInnerPadding(), textBlockScreen);
      this.textField.setCursorListener(this::scrollToCursor);
      this.boldButton = textBlockScreen.boldButton;
      this.italicButton = textBlockScreen.italicButton;
      this.underlineButton = textBlockScreen.underlineButton;
      this.strikethroughButton = textBlockScreen.strikethroughButton;
      this.obfuscatedButton = textBlockScreen.obfuscatedButton;
      this.colorWidget = textBlockScreen.colorWidget;
      this.fontList = textBlockScreen.fontList;
      this.textBlockScreen = textBlockScreen;
   }

   public void setCharacterLimit(int characterLimit) {
      this.textField.setCharacterLimit(characterLimit);
   }

   public void setValueListener(Consumer<List<Component>> valueListener) {
      this.textField.setValueListener(valueListener);
   }

   public String getValue() {
      return this.textField.getPlainText();
   }

   public void setValue(String fullText) {
      this.textField.setValue(List.of(Component.literal(fullText)));
   }

   public void setValue(String value, boolean allowOverflowLineLimit) {
      this.textField.setValue(List.of(Component.literal(value)));
   }

   public void setValue(List<Component> components) {
      this.textField.setValue(components);
   }

   public List<Component> getStyledValue() {
      return this.textField.getComponents();
   }

   public void setStyledValue(List<Component> components) {
      this.textField.setValue(components);
   }

   public void updateWidgetNarration(NarrationElementOutput output) {
      output.add(NarratedElementType.TITLE, Component.translatable("gui.narrate.editBox", new Object[]{this.getMessage(), this.getValue()}));
   }

   public void onClick(MouseButtonEvent event, boolean doubleClick) {
      if (!doubleClick) {
         this.textField.setSelecting(event.hasShiftDown());
         this.seekCursorScreen(event.x(), event.y());
      }
   }

   protected void onDrag(MouseButtonEvent event, double dx, double dy) {
      this.textField.setSelecting(true);
      this.seekCursorScreen(event.x(), event.y());
      this.textField.setSelecting(event.hasShiftDown());
   }

   public boolean keyPressed(KeyEvent event) {
      return this.textField.keyPressed(event);
   }

   public boolean charTyped(CharacterEvent event) {
      if (this.visible && this.isFocused() && event.isAllowedChatCharacter()) {
         Component component = Component.literal(event.codepointAsString())
            .withStyle(
               Style.EMPTY
                  .withBold((Boolean)this.boldButton.getValue())
                  .withItalic((Boolean)this.italicButton.getValue())
                  .withUnderlined((Boolean)this.underlineButton.getValue())
                  .withStrikethrough((Boolean)this.strikethroughButton.getValue())
                  .withObfuscated((Boolean)this.obfuscatedButton.getValue())
            );
         this.textField.insertStyledText(component);
         return true;
      } else {
         return false;
      }
   }

   public boolean preeditUpdated(@Nullable PreeditEvent event) {
      this.preeditOverlay = event != null ? new IMEPreeditOverlay(event, this.font, 10) : null;
      return true;
   }

   protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      String value = this.textField.getPlainText();
      List<Component> components = this.textField.getComponents();
      if (value.isEmpty() && !this.isFocused()) {
         graphics.textWithWordWrap(this.font, this.placeholder, this.getInnerLeft(), this.getInnerTop(), this.width - this.totalInnerPadding(), -857677600);
      } else {
         int cursor = this.textField.cursor();
         boolean showCursor = this.isFocused() && TextCursorUtils.isCursorVisible(Util.getMillis() - this.focusedTime);
         boolean needsValidCursorPos = this.preeditOverlay != null;
         boolean insertCursor = cursor < value.length();
         int cursorX = 0;
         int cursorY = 0;
         int drawTop = this.getInnerTop();
         int innerLeft = this.getInnerLeft();
         boolean hasDrawnCursor = false;

         for (StyledMultilineTextField.StringView lineView : this.textField.iterateLines()) {
            boolean lineWithinVisibleBounds = this.withinContentAreaTopBottom(drawTop, drawTop + 9);
            if (!hasDrawnCursor && (needsValidCursorPos || showCursor) && insertCursor && cursor >= lineView.beginIndex() && cursor <= lineView.endIndex()) {
               if (lineWithinVisibleBounds) {
                  int xPos = innerLeft;

                  for (StyledMultiLineEditBox.StyledSegment seg : this.getStyledSegments(lineView.beginIndex(), cursor)) {
                     Component styledComp = Component.literal(seg.text).setStyle(seg.style);
                     graphics.text(this.font, styledComp, xPos, drawTop, this.textColor, this.textShadow);
                     xPos += this.font.width(styledComp);
                  }

                  cursorX = xPos;
                  cursorY = drawTop;
                  if (showCursor) {
                     TextCursorUtils.extractInsertCursor(graphics, xPos, drawTop, this.cursorColor, 10);
                  }

                  for (StyledMultiLineEditBox.StyledSegment seg : this.getStyledSegments(cursor, lineView.endIndex())) {
                     Component styledComp = Component.literal(seg.text).setStyle(seg.style);
                     graphics.text(this.font, styledComp, xPos, drawTop, this.textColor, this.textShadow);
                     xPos += this.font.width(styledComp);
                  }

                  hasDrawnCursor = true;
               }
            } else if (lineWithinVisibleBounds) {
               int xPos = innerLeft;

               for (StyledMultiLineEditBox.StyledSegment seg : this.getStyledSegments(lineView.beginIndex(), lineView.endIndex())) {
                  Component styledComp = Component.literal(seg.text).setStyle(seg.style);
                  graphics.text(this.font, styledComp, xPos, drawTop, this.textColor, this.textShadow);
                  xPos += this.font.width(styledComp);
               }

               if ((needsValidCursorPos || showCursor) && !insertCursor) {
                  cursorX = xPos;
                  cursorY = drawTop;
               }
            }

            drawTop += 9;
         }

         if (showCursor && !insertCursor && this.withinContentAreaTopBottom(cursorY, cursorY + 9)) {
            TextCursorUtils.extractAppendCursor(graphics, this.font, cursorX, cursorY, this.cursorColor, this.textShadow);
         }

         if (this.textField.hasSelection()) {
            StyledMultilineTextField.StringView selection = this.textField.getSelected();
            int drawX = this.getInnerLeft();
            drawTop = this.getInnerTop();

            for (StyledMultilineTextField.StringView lineView : this.textField.iterateLines()) {
               if (selection.beginIndex() > lineView.endIndex()) {
                  drawTop += 9;
               } else {
                  if (lineView.beginIndex() > selection.endIndex()) {
                     break;
                  }

                  if (this.withinContentAreaTopBottom(drawTop, drawTop + 9)) {
                     int drawBegin = this.getStyledWidth(lineView.beginIndex(), Math.max(selection.beginIndex(), lineView.beginIndex()));
                     int drawEnd;
                     if (selection.endIndex() > lineView.endIndex()) {
                        drawEnd = this.width - this.innerPadding();
                     } else {
                        drawEnd = this.getStyledWidth(lineView.beginIndex(), selection.endIndex());
                     }

                     graphics.textHighlight(drawX + drawBegin, drawTop, drawX + drawEnd, drawTop + 9, true);
                  }

                  drawTop += 9;
               }
            }
         }

         if (this.isHovered()) {
            graphics.requestCursor(CursorTypes.IBEAM);
         }

         if (this.preeditOverlay != null) {
            this.preeditOverlay.updateInputPosition(cursorX, cursorY);
            graphics.setPreeditOverlay(this.preeditOverlay);
         }
      }
   }

   protected void extractDecorations(GuiGraphicsExtractor graphics) {
      super.extractDecorations(graphics);
      if (this.textField.hasCharacterLimit()) {
         int characterLimit = this.textField.characterLimit();
         Component countText = Component.translatable(
            "gui.multiLineEditBox.character_limit", new Object[]{this.textField.getPlainText().length(), characterLimit}
         );
         graphics.text(this.font, countText, this.getX() + this.width - this.font.width(countText), this.getY() + this.height + 4, -6250336);
      }
   }

   public int getInnerHeight() {
      return 9 * this.textField.getLineCount();
   }

   private void scrollToCursor() {
      double scrollAmount = this.scrollAmount();
      StyledMultilineTextField.StringView firstFullyVisibleLine = this.textField.getLineView((int)(scrollAmount / 9.0));
      if (this.textField.cursor() <= firstFullyVisibleLine.beginIndex()) {
         scrollAmount = this.textField.getLineAtCursor() * 9;
      } else {
         StyledMultilineTextField.StringView lastFullyVisibleLine = this.textField.getLineView((int)((scrollAmount + this.height) / 9.0) - 1);
         if (this.textField.cursor() > lastFullyVisibleLine.endIndex()) {
            scrollAmount = this.textField.getLineAtCursor() * 9 - this.height + 9 + this.totalInnerPadding();
         }
      }

      this.setScrollAmount(scrollAmount);
   }

   private void seekCursorScreen(double x, double y) {
      double mouseX = x - this.getX() - this.innerPadding();
      double mouseY = y - this.getY() - this.innerPadding() + this.scrollAmount();
      this.textField.seekCursorToPoint(mouseX, mouseY);
   }

   public void setFocused(boolean focused) {
      super.setFocused(focused);
      if (focused) {
         this.focusedTime = Util.getMillis();
      }

      Minecraft.getInstance().onTextInputFocusChange(this, focused);
   }

   public void setTextStyle() {
      if (this.textField.hasSelection()) {
         this.textField
            .applyStyleToSelection(
               Style.EMPTY
                  .withBold((Boolean)this.boldButton.getValue())
                  .withItalic((Boolean)this.italicButton.getValue())
                  .withUnderlined((Boolean)this.underlineButton.getValue())
                  .withStrikethrough((Boolean)this.strikethroughButton.getValue())
                  .withObfuscated((Boolean)this.obfuscatedButton.getValue())
            );
         this.syncSelectionStyle();
         this.textBlockScreen.updateComponentLines(this.textField.getComponents());
      }
   }

   public void setColorTextStyle() {
      if (this.textField.hasSelection()) {
         this.textField
            .applyStyleToSelection(
               Style.EMPTY
                  .withBold((Boolean)this.boldButton.getValue())
                  .withItalic((Boolean)this.italicButton.getValue())
                  .withUnderlined((Boolean)this.underlineButton.getValue())
                  .withStrikethrough((Boolean)this.strikethroughButton.getValue())
                  .withObfuscated((Boolean)this.obfuscatedButton.getValue())
                  .withColor(this.colorWidget.getColor())
            );
         this.syncSelectionStyle();
         this.textBlockScreen.updateComponentLines(this.textField.getComponents());
      }
   }

   public void setFontTextStyle() {
      if (this.textField.hasSelection()) {
         this.textField
            .applyStyleToSelection(
               Style.EMPTY
                  .withBold((Boolean)this.boldButton.getValue())
                  .withItalic((Boolean)this.italicButton.getValue())
                  .withUnderlined((Boolean)this.underlineButton.getValue())
                  .withStrikethrough((Boolean)this.strikethroughButton.getValue())
                  .withObfuscated((Boolean)this.obfuscatedButton.getValue()),
               this.fontList.getSelectedFont()
            );
         this.syncSelectionStyle();
         this.textBlockScreen.updateComponentLines(this.textField.getComponents());
      }
   }

   private void syncSelectionStyle() {
      if (this.textField.hasSelection()) {
         Style selectionStyle = this.getUniformSelectionStyle();
         if (selectionStyle != null) {
            this.boldButton.setValue(this.toBool(selectionStyle.isBold()));
            this.italicButton.setValue(this.toBool(selectionStyle.isItalic()));
            this.underlineButton.setValue(this.toBool(selectionStyle.isUnderlined()));
            this.strikethroughButton.setValue(this.toBool(selectionStyle.isStrikethrough()));
            this.obfuscatedButton.setValue(this.toBool(selectionStyle.isObfuscated()));
            if (selectionStyle.getColor() != null) {
               int value = selectionStyle.getColor().getValue();
               this.colorWidget.setColor(value);
               this.textBlockScreen.colorButton.color = value;
            }
         }
      }
   }

   private Style getUniformSelectionStyle() {
      if (!this.textField.hasSelection()) {
         return null;
      } else {
         List<Component> components = this.textField.getComponents();
         int start = this.textField.getSelectionStart();
         int end = this.textField.getSelectionEnd();
         int currentIndex = 0;
         Style style = null;

         for (Component component : components) {
            String text = component.getString();
            int componentEnd = currentIndex + text.length();
            if (componentEnd <= start) {
               currentIndex = componentEnd;
            } else {
               if (currentIndex >= end) {
                  break;
               }

               if (!text.isEmpty()) {
                  Style componentStyle = component.getStyle();
                  if (style == null) {
                     style = componentStyle;
                  } else if (!style.equals(componentStyle)) {
                     return null;
                  }
               }

               currentIndex = componentEnd;
            }
         }

         return style;
      }
   }

   private boolean toBool(Boolean value) {
      return Boolean.TRUE.equals(value);
   }

   public void clearStyle() {
      if (this.textField.hasSelection()) {
         this.textField.applyStyleToSelection(Style.EMPTY, Minecraft.DEFAULT_FONT);
         this.syncSelectionStyle();
         this.textBlockScreen.updateComponentLines(this.textField.getComponents());
      }
   }

   private List<StyledMultiLineEditBox.StyledSegment> getStyledSegments(int beginIndex, int endIndex) {
      List<StyledMultiLineEditBox.StyledSegment> segments = new ArrayList<>();
      List<Component> components = this.textField.getComponents();
      int currentIndex = 0;

      for (Component comp : components) {
         String text = comp.getString();
         int compEnd = currentIndex + text.length();
         if (compEnd <= beginIndex) {
            currentIndex = compEnd;
         } else {
            if (currentIndex >= endIndex) {
               break;
            }

            int segStart = Math.max(currentIndex, beginIndex);
            int segEnd = Math.min(compEnd, endIndex);
            if (segEnd > segStart) {
               String segText = text.substring(segStart - currentIndex, segEnd - currentIndex);
               segments.add(new StyledMultiLineEditBox.StyledSegment(segText, comp.getStyle()));
            }

            currentIndex = compEnd;
         }
      }

      return segments;
   }

   private int getStyledWidth(int beginIndex, int endIndex) {
      int width = 0;

      for (StyledMultiLineEditBox.StyledSegment seg : this.getStyledSegments(beginIndex, endIndex)) {
         width += this.font.width(Component.literal(seg.text).setStyle(seg.style));
      }

      return width;
   }

   public static StyledMultiLineEditBox.Builder builder(Font font) {
      return new StyledMultiLineEditBox.Builder(font);
   }

   public static class Builder {
      private final Font font;
      private int x;
      private int y;
      private Component placeholder = Component.empty();
      private int textColor = -2039584;
      private boolean textShadow = true;
      private int cursorColor = -3092272;
      private boolean showBackground = true;
      private boolean showDecorations = true;
      private TextBlockScreen textBlockScreen;

      public Builder(Font font) {
         this.font = font;
      }

      public StyledMultiLineEditBox.Builder setX(int x) {
         this.x = x;
         return this;
      }

      public StyledMultiLineEditBox.Builder setY(int y) {
         this.y = y;
         return this;
      }

      public StyledMultiLineEditBox.Builder setPlaceholder(Component placeholder) {
         this.placeholder = placeholder;
         return this;
      }

      public StyledMultiLineEditBox.Builder setTextColor(int textColor) {
         this.textColor = textColor;
         return this;
      }

      public StyledMultiLineEditBox.Builder setTextShadow(boolean textShadow) {
         this.textShadow = textShadow;
         return this;
      }

      public StyledMultiLineEditBox.Builder setCursorColor(int cursorColor) {
         this.cursorColor = cursorColor;
         return this;
      }

      public StyledMultiLineEditBox.Builder setShowBackground(boolean showBackground) {
         this.showBackground = showBackground;
         return this;
      }

      public StyledMultiLineEditBox.Builder setShowDecorations(boolean showDecorations) {
         this.showDecorations = showDecorations;
         return this;
      }

      public StyledMultiLineEditBox.Builder setTextBlockScreen(TextBlockScreen textBlockScreen) {
         this.textBlockScreen = textBlockScreen;
         return this;
      }

      public StyledMultiLineEditBox build(int width, int height, Component narration) {
         return new StyledMultiLineEditBox(
            this.font,
            this.x,
            this.y,
            width,
            height,
            this.placeholder,
            narration,
            this.textColor,
            this.textShadow,
            this.cursorColor,
            this.showBackground,
            this.showDecorations,
            this.textBlockScreen
         );
      }
   }

   private record StyledSegment(String text, Style style) {
   }
}
