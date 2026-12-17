package com.yuushya.modelling.gui.widget;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.yuushya.modelling.gui.textblock.TextBlockScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.FontDescription.Resource;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class StyledMultilineTextField {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int NO_LIMIT = Integer.MAX_VALUE;
   private static final int LINE_SEEK_PIXEL_BIAS = 2;
   private final Font font;
   private final List<StyledMultilineTextField.StringView> displayLines = Lists.newArrayList();
   private final List<Component> components;
   private final int width;
   private final TextBlockScreen textBlockScreen;
   private MutableComponent combinedText;
   private String plainText;
   private int cursor;
   private int selectCursor;
   private boolean selecting;
   private int characterLimit = Integer.MAX_VALUE;
   private Consumer<List<Component>> valueListener = components -> {};
   private Runnable cursorListener = () -> {};

   public StyledMultilineTextField(Font font, int width, TextBlockScreen textBlockScreen) {
      this.font = font;
      this.width = width;
      this.components = new ArrayList<>();
      this.combinedText = Component.empty();
      this.plainText = "";
      this.textBlockScreen = textBlockScreen;
      this.setValue(new ArrayList<>());
   }

   public int characterLimit() {
      return this.characterLimit;
   }

   public void setCharacterLimit(int characterLimit) {
      if (characterLimit < 0) {
         throw new IllegalArgumentException("Character limit cannot be negative");
      } else {
         this.characterLimit = characterLimit;
      }
   }

   public void setCursorListener(Runnable cursorListener) {
      this.cursorListener = cursorListener;
   }

   public boolean hasCharacterLimit() {
      return this.characterLimit != Integer.MAX_VALUE;
   }

   public void setValue(List<Component> components) {
      this.components.clear();
      this.components.addAll(mergeSameStyle(components));
      this.rebuildCombinedText();
      this.cursor = this.plainText.length();
      this.selectCursor = this.cursor;
      this.onValueChange();
   }

   public List<Component> getComponents() {
      return new ArrayList<>(this.components);
   }

   public void insertText(String text) {
      this.insertStyledText(Component.literal(text));
   }

   public void insertStyledText(Component component) {
      if (!component.getString().isEmpty() || this.hasSelection()) {
         String insertText = StringUtil.filterText(component.getString(), true);
         if (this.hasCharacterLimit()) {
            int availableSpace = this.characterLimit - this.plainText.length() + this.getSelectedText().length();
            if (insertText.length() > availableSpace) {
               insertText = insertText.substring(0, availableSpace);
            }
         }

         StyledMultilineTextField.StringView selection = this.getSelected();
         List<Component> newComponents = new ArrayList<>();
         int currentIndex = 0;
         boolean inserted = false;

         for (Component comp : this.components) {
            String compText = comp.getString();
            int compLength = compText.length();
            int compEnd = currentIndex + compLength;
            if (compEnd <= selection.beginIndex) {
               newComponents.add(comp);
               currentIndex = compEnd;
            } else if (currentIndex >= selection.endIndex) {
               newComponents.add(comp);
               currentIndex = compEnd;
            } else {
               if (!inserted) {
                  if (currentIndex < selection.beginIndex) {
                     int beforeLen = selection.beginIndex - currentIndex;
                     String beforeText = compText.substring(0, beforeLen);
                     newComponents.add(Component.literal(beforeText).setStyle(comp.getStyle()));
                  }

                  if (!insertText.isEmpty()) {
                     newComponents.add(Component.literal(insertText).setStyle(component.getStyle()));
                  }

                  if (compEnd > selection.endIndex) {
                     int afterStart = selection.endIndex - currentIndex;
                     String afterText = compText.substring(afterStart);
                     newComponents.add(Component.literal(afterText).setStyle(comp.getStyle()));
                  }

                  inserted = true;
               } else if (compEnd > selection.endIndex) {
                  int afterStart = selection.endIndex - currentIndex;
                  String afterText = compText.substring(afterStart);
                  newComponents.add(Component.literal(afterText).setStyle(comp.getStyle()));
               }

               currentIndex = compEnd;
            }
         }

         if (!inserted && !insertText.isEmpty()) {
            newComponents.add(Component.literal(insertText).setStyle(component.getStyle()));
         }

         this.components.clear();
         this.components.addAll(mergeSameStyle(newComponents));
         this.textBlockScreen.updateComponentLines(this.components);
         this.cursor = selection.beginIndex + insertText.length();
         this.selectCursor = this.cursor;
         this.rebuildCombinedText();
         this.onValueChange();
      }
   }

   public void applyStyleToSelection(Style style) {
      this.applyStyleToSelection(style, null);
   }

   public void applyStyleToSelection(Style style, @Nullable Identifier font) {
      if (this.hasSelection()) {
         if (style == null) {
            style = Style.EMPTY;
         }

         StyledMultilineTextField.StringView selection = this.getSelected();
         List<Component> newComponents = new ArrayList<>();
         int currentIndex = 0;

         for (Component comp : this.components) {
            String compText = comp.getString();
            int compLength = compText.length();
            int compEnd = currentIndex + compLength;
            if (compEnd > selection.beginIndex && currentIndex < selection.endIndex) {
               Style compStyle = comp.getStyle();
               Style applyStyle = style;
               if (font != null) {
                  applyStyle = style.withFont(new Resource(font));
               }

               if (currentIndex < selection.beginIndex) {
                  int beforeEnd = selection.beginIndex - currentIndex;
                  if (beforeEnd > 0) {
                     newComponents.add(Component.literal(compText.substring(0, beforeEnd)).setStyle(compStyle));
                  }
               }

               int selectedStart = Math.max(0, selection.beginIndex - currentIndex);
               int selectedEnd = Math.min(compLength, selection.endIndex - currentIndex);
               if (selectedEnd > selectedStart) {
                  TextColor newTextColor = applyStyle.getColor();
                  TextColor oldTextColor = compStyle.getColor();
                  if (newTextColor != null && !newTextColor.equals(oldTextColor)) {
                     newComponents.add(Component.literal(compText.substring(selectedStart, selectedEnd)).setStyle(applyStyle.withColor(newTextColor)));
                  } else if (oldTextColor != null) {
                     newComponents.add(Component.literal(compText.substring(selectedStart, selectedEnd)).setStyle(applyStyle.withColor(oldTextColor)));
                  } else {
                     newComponents.add(Component.literal(compText.substring(selectedStart, selectedEnd)).setStyle(applyStyle));
                  }
               }

               if (selection.endIndex < compEnd) {
                  int afterStart = Math.max(0, selection.endIndex - currentIndex);
                  if (afterStart < compLength) {
                     newComponents.add(Component.literal(compText.substring(afterStart)).setStyle(compStyle));
                  }
               }
            } else {
               newComponents.add(comp);
            }

            currentIndex = compEnd;
         }

         this.components.clear();
         this.components.addAll(mergeSameStyle(newComponents));
         this.selectCursor = selection.beginIndex;
         this.cursor = selection.endIndex;
         this.rebuildCombinedText();
         this.onValueChange();
      }
   }

   public void deleteText(int dir) {
      if (!this.hasSelection()) {
         this.selectCursor = Mth.clamp(this.cursor + dir, 0, this.plainText.length());
      }

      this.insertText("");
   }

   public int cursor() {
      return this.cursor;
   }

   public StyledMultilineTextField.StringView getSelected() {
      return new StyledMultilineTextField.StringView(Math.min(this.selectCursor, this.cursor), Math.max(this.selectCursor, this.cursor));
   }

   public int getSelectionStart() {
      return Math.min(this.selectCursor, this.cursor);
   }

   public int getSelectionEnd() {
      return Math.max(this.selectCursor, this.cursor);
   }

   public void seekCursor(StyledMultilineTextField.Whence whence, int cursor) {
      switch (whence) {
         case ABSOLUTE:
            this.cursor = cursor;
            break;
         case RELATIVE:
            this.cursor += cursor;
            break;
         case END:
            this.cursor = this.plainText.length() + cursor;
      }

      this.cursor = Mth.clamp(this.cursor, 0, this.plainText.length());
      this.cursorListener.run();
      if (!this.selecting) {
         this.selectCursor = this.cursor;
      }
   }

   public void seekCursorLine(int lineOffset) {
      if (lineOffset != 0) {
         StyledMultilineTextField.StringView currentLine = this.getCursorLineView();
         int oldCursorLeft = this.font.width(this.plainText.substring(currentLine.beginIndex(), this.cursor())) + 2;
         StyledMultilineTextField.StringView targetLine = this.getCursorLineView(lineOffset);
         int newCursor = this.font.plainSubstrByWidth(this.plainText.substring(targetLine.beginIndex(), targetLine.endIndex()), oldCursorLeft).length();
         this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, targetLine.beginIndex() + newCursor);
      }
   }

   public void seekCursorToPoint(double x, double y) {
      int lineIndex = Mth.clamp(Mth.floor(y / 9.0), 0, this.displayLines.size() - 1);
      StyledMultilineTextField.StringView line = this.displayLines.get(lineIndex);
      int charOffset = this.font.plainSubstrByWidth(this.plainText.substring(line.beginIndex(), line.endIndex()), Mth.floor(x)).length();
      this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, line.beginIndex() + charOffset);
   }

   public int getLineCount() {
      return this.displayLines.size();
   }

   public int getLineAtCursor() {
      for (int i = 0; i < this.displayLines.size(); i++) {
         StyledMultilineTextField.StringView view = this.displayLines.get(i);
         if (this.cursor >= view.beginIndex() && this.cursor <= view.endIndex()) {
            return i;
         }
      }

      return -1;
   }

   public StyledMultilineTextField.StringView getLineView(int lineNumber) {
      return this.displayLines.get(Mth.clamp(lineNumber, 0, this.displayLines.size() - 1));
   }

   public Iterable<StyledMultilineTextField.StringView> iterateLines() {
      return this.displayLines;
   }

   private StyledMultilineTextField.StringView getCursorLineView() {
      return this.getCursorLineView(0);
   }

   private StyledMultilineTextField.StringView getCursorLineView(int lineOffset) {
      int lineIndex = this.getLineAtCursor();
      if (lineIndex < 0) {
         LOGGER.error("Cursor is not within text (cursor = {}, length = {})", this.cursor, this.plainText.length());
         return this.displayLines.getLast();
      } else {
         return this.displayLines.get(Mth.clamp(lineIndex + lineOffset, 0, this.displayLines.size() - 1));
      }
   }

   public boolean keyPressed(KeyEvent event) {
      this.selecting = event.hasShiftDown();
      int keyCode = event.key();
      if (event.isSelectAll()) {
         this.cursor = this.plainText.length();
         this.selectCursor = 0;
         return true;
      } else if (event.isCopy()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         return true;
      } else if (event.isPaste()) {
         this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
         return true;
      } else if (event.isCut()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         this.insertText("");
         return true;
      } else {
         return switch (keyCode) {
            case 257, 335 -> {
               this.insertText("\n");
               yield true;
            }
            case 259 -> {
               if (event.hasControlDownWithQuirk()) {
                  StyledMultilineTextField.StringView word = this.getPreviousWord();
                  this.deleteText(word.beginIndex() - this.cursor());
               } else {
                  this.deleteText(-1);
               }

               yield true;
            }
            case 261 -> {
               if (event.hasControlDownWithQuirk()) {
                  StyledMultilineTextField.StringView word = this.getNextWord();
                  this.deleteText(word.beginIndex() - this.cursor());
               } else {
                  this.deleteText(1);
               }

               yield true;
            }
            case 262 -> {
               if (event.hasControlDownWithQuirk()) {
                  StyledMultilineTextField.StringView word = this.getNextWord();
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, word.beginIndex());
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.RELATIVE, 1);
               }

               yield true;
            }
            case 263 -> {
               if (event.hasControlDownWithQuirk()) {
                  StyledMultilineTextField.StringView word = this.getPreviousWord();
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, word.beginIndex());
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.RELATIVE, -1);
               }

               yield true;
            }
            case 264 -> {
               if (!event.hasControlDownWithQuirk()) {
                  this.seekCursorLine(1);
               }

               yield true;
            }
            case 265 -> {
               if (!event.hasControlDownWithQuirk()) {
                  this.seekCursorLine(-1);
               }

               yield true;
            }
            case 266 -> {
               this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, 0);
               yield true;
            }
            case 267 -> {
               this.seekCursor(StyledMultilineTextField.Whence.END, 0);
               yield true;
            }
            case 268 -> {
               if (event.hasControlDownWithQuirk()) {
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, 0);
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, this.getCursorLineView().beginIndex());
               }

               yield true;
            }
            case 269 -> {
               if (event.hasControlDownWithQuirk()) {
                  this.seekCursor(StyledMultilineTextField.Whence.END, 0);
               } else {
                  this.seekCursor(StyledMultilineTextField.Whence.ABSOLUTE, this.getCursorLineView().endIndex());
               }

               yield true;
            }
            default -> false;
         };
      }
   }

   public boolean hasSelection() {
      return this.selectCursor != this.cursor;
   }

   @VisibleForTesting
   public String getSelectedText() {
      StyledMultilineTextField.StringView selection = this.getSelected();
      return this.plainText.substring(selection.beginIndex(), selection.endIndex());
   }

   @VisibleForTesting
   public StyledMultilineTextField.StringView getPreviousWord() {
      if (this.plainText.isEmpty()) {
         return StyledMultilineTextField.StringView.EMPTY;
      } else {
         int startPosition = Mth.clamp(this.cursor, 0, this.plainText.length() - 1);

         while (startPosition > 0 && Character.isWhitespace(this.plainText.charAt(startPosition - 1))) {
            startPosition--;
         }

         while (startPosition > 0 && !Character.isWhitespace(this.plainText.charAt(startPosition - 1))) {
            startPosition--;
         }

         return new StyledMultilineTextField.StringView(startPosition, this.getWordEndPosition(startPosition));
      }
   }

   @VisibleForTesting
   public StyledMultilineTextField.StringView getNextWord() {
      if (this.plainText.isEmpty()) {
         return StyledMultilineTextField.StringView.EMPTY;
      } else {
         int startPosition = Mth.clamp(this.cursor, 0, this.plainText.length() - 1);

         while (startPosition < this.plainText.length() && !Character.isWhitespace(this.plainText.charAt(startPosition))) {
            startPosition++;
         }

         while (startPosition < this.plainText.length() && Character.isWhitespace(this.plainText.charAt(startPosition))) {
            startPosition++;
         }

         return new StyledMultilineTextField.StringView(startPosition, this.getWordEndPosition(startPosition));
      }
   }

   private int getWordEndPosition(int from) {
      int end = from;

      while (end < this.plainText.length() && !Character.isWhitespace(this.plainText.charAt(end))) {
         end++;
      }

      return end;
   }

   private static List<Component> mergeSameStyle(List<Component> list) {
      List<Component> merged = new ArrayList<>();

      for (Component comp : list) {
         if (merged.isEmpty()) {
            merged.add(comp);
         } else {
            Component last = merged.get(merged.size() - 1);
            if (last.getStyle().equals(comp.getStyle())) {
               String newText = last.getString() + comp.getString();
               Component var6 = Component.literal(newText).setStyle(last.getStyle());
               merged.set(merged.size() - 1, var6);
            } else {
               merged.add(comp);
            }
         }
      }

      return merged;
   }

   private void rebuildCombinedText() {
      this.combinedText = Component.empty();

      for (Component component : this.components) {
         this.combinedText.append(component);
      }

      this.plainText = this.combinedText.getString();
      if (this.hasCharacterLimit() && this.plainText.length() > this.characterLimit) {
         List<Component> truncated = new ArrayList<>();
         int count = 0;

         for (Component comp : this.components) {
            String text = comp.getString();
            if (count + text.length() > this.characterLimit) {
               int remaining = this.characterLimit - count;
               if (remaining > 0) {
                  truncated.add(Component.literal(text.substring(0, remaining)).setStyle(comp.getStyle()));
               }
               break;
            }

            truncated.add(comp);
            count += text.length();
         }

         this.components.clear();
         this.components.addAll(truncated);
         this.combinedText = Component.empty();

         for (Component comp : this.components) {
            this.combinedText.append(comp);
         }

         this.plainText = this.combinedText.getString();
      }
   }

   private void onValueChange() {
      this.reflowDisplayLines();
      this.valueListener.accept(this.getComponents());
      this.cursorListener.run();
   }

   private void reflowDisplayLines() {
      this.displayLines.clear();
      if (this.plainText.isEmpty()) {
         this.displayLines.add(StyledMultilineTextField.StringView.EMPTY);
      } else {
         this.font
            .getSplitter()
            .splitLines(
               this.plainText,
               this.width,
               Style.EMPTY,
               false,
               (style, start, end) -> this.displayLines.add(new StyledMultilineTextField.StringView(start, end))
            );
         if (this.plainText.charAt(this.plainText.length() - 1) == '\n') {
            this.displayLines.add(new StyledMultilineTextField.StringView(this.plainText.length(), this.plainText.length()));
         }
      }
   }

   @Generated
   public String getPlainText() {
      return this.plainText;
   }

   @Generated
   public void setSelecting(boolean selecting) {
      this.selecting = selecting;
   }

   @Generated
   public void setValueListener(Consumer<List<Component>> valueListener) {
      this.valueListener = valueListener;
   }

   public record StringView(int beginIndex, int endIndex) {
      private static final StyledMultilineTextField.StringView EMPTY = new StyledMultilineTextField.StringView(0, 0);
   }

   public static enum Whence {
      ABSOLUTE,
      RELATIVE,
      END;
   }
}
