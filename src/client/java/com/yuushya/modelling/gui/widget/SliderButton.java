package com.yuushya.modelling.gui.widget;

import com.yuushya.modelling.gui.validate.ValidateRange;
import java.util.function.Consumer;
import lombok.Generated;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.OptionInstance.CaptionBasedToString;
import net.minecraft.client.OptionInstance.TooltipSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SliderButton<T extends Comparable<T>> extends AbstractSliderButton {
   private final CaptionBasedToString<T> captionBasedToString;
   private final T initialValue;
   private final Component caption;
   private ValidateRange<T> validateRange;
   private final TooltipSupplier<T> tooltipSupplier;
   private final Consumer<SliderButton<T>> onMouseOver;
   private final Consumer<T> onValueChanged;

   public SliderButton(
      Component caption,
      int x,
      int y,
      int width,
      int height,
      TooltipSupplier<T> tooltipSupplier,
      CaptionBasedToString<T> captionBasedToString,
      ValidateRange<T> validateRange,
      T initialValue,
      Consumer<SliderButton<T>> onMouseOver,
      Consumer<T> onValueChanged
   ) {
      super(x, y, width, height, CommonComponents.EMPTY, validateRange.toSliderValue(initialValue));
      this.caption = caption;
      this.initialValue = initialValue;
      this.validateRange = validateRange;
      this.tooltipSupplier = tooltipSupplier;
      this.captionBasedToString = captionBasedToString;
      this.onMouseOver = onMouseOver;
      this.onValueChanged = onValueChanged;
      this.updateMessage();
   }

   public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.extractWidgetRenderState(guiGraphics, mouseX, mouseY, partialTick);
      if (this.isHovered) {
         this.onMouseOver.accept(this);
      }
   }

   protected void updateMessage() {
      T value = this.validateRange.fromSliderValue(this.value);
      T object = this.validateRange.validateValue(value).orElse(this.initialValue);
      this.setMessage(this.captionBasedToString.toString(this.caption, object));
      this.setTooltip(this.tooltipSupplier.apply(object));
   }

   protected void applyValue() {
      T value = this.validateRange.fromSliderValue(this.value);
      T object = this.validateRange.validateValue(value).orElseGet(() -> this.initialValue);
      this.onValueChanged.accept(object);
   }

   public static <R extends Comparable<R>> SliderButton.Builder<R> builder(Component caption, ValidateRange<R> validateRange, Consumer<R> onValueChanged) {
      return new SliderButton.Builder<>(caption, validateRange, onValueChanged);
   }

   public void setValidatedValue(T value) {
      this.setValue(this.validateRange.toSliderValue(value));
   }

   public void setInitialValidatedValue(T value) {
      this.value = this.validateRange.toSliderValue(value);
      this.updateMessage();
   }

   public void applyValidatedValue(T value) {
      T object = this.validateRange.validateValue(value).orElseGet(() -> this.initialValue);
      this.onValueChanged.accept(object);
   }

   public T getValidatedValue() {
      return this.validateRange.fromSliderValue(this.value);
   }

   public void setValue(double value) {
      double d = this.value;
      this.value = Mth.clamp(value, 0.0, 1.0);
      if (d != this.value) {
         this.applyValue();
      }

      this.updateMessage();
   }

   public void setStep(T step) {
      this.validateRange.setStep(step);
   }

   public T getStep() {
      return this.validateRange.getStep();
   }

   @Generated
   public Component getCaption() {
      return this.caption;
   }

   @Generated
   public void setValidateRange(ValidateRange<T> validateRange) {
      this.validateRange = validateRange;
   }

   @Generated
   public ValidateRange<T> getValidateRange() {
      return this.validateRange;
   }

   public static class Builder<R extends Comparable<R>> {
      private int x;
      private int y;
      private int width = 150;
      private int height = 20;
      private CaptionBasedToString<R> captionBasedToString = (captionx, number) -> captionx;
      private TooltipSupplier<R> tooltipSupplier = OptionInstance.noTooltip();
      private R initialValue;
      private final Component caption;
      private final ValidateRange<R> validateRange;
      private final Consumer<R> onValueChanged;
      private Consumer<SliderButton<R>> onMouseOver = btn -> {};
      private R step;

      public Builder(Component caption, ValidateRange<R> validateRange, Consumer<R> onValueChanged) {
         this.caption = caption;
         this.onValueChanged = onValueChanged;
         this.validateRange = validateRange;
         this.initialValue = validateRange.defaultValue();
      }

      public SliderButton.Builder<R> pos(int x, int y) {
         this.x = x;
         this.y = y;
         return this;
      }

      public SliderButton.Builder<R> width(int width) {
         this.width = width;
         return this;
      }

      public SliderButton.Builder<R> size(int width, int height) {
         this.width = width;
         this.height = height;
         return this;
      }

      public SliderButton.Builder<R> bounds(int x, int y, int width, int height) {
         return this.pos(x, y).size(width, height);
      }

      public SliderButton.Builder<R> text(CaptionBasedToString<R> textCalculate) {
         this.captionBasedToString = textCalculate;
         return this;
      }

      public SliderButton.Builder<R> tooltip(TooltipSupplier<R> tooltipSupplier) {
         this.tooltipSupplier = tooltipSupplier;
         return this;
      }

      public SliderButton.Builder<R> onMouseOver(Consumer<SliderButton<R>> onMouseOver) {
         this.onMouseOver = onMouseOver;
         return this;
      }

      public SliderButton.Builder<R> initial(R number) {
         this.initialValue = number;
         return this;
      }

      public SliderButton.Builder<R> step(R step) {
         this.step = step;
         return this;
      }

      public SliderButton<R> build() {
         this.validateRange.setStep(this.step);
         return new SliderButton<>(
            this.caption,
            this.x,
            this.y,
            this.width,
            this.height,
            this.tooltipSupplier,
            this.captionBasedToString,
            this.validateRange,
            this.initialValue,
            this.onMouseOver,
            this.onValueChanged
         );
      }
   }
}
