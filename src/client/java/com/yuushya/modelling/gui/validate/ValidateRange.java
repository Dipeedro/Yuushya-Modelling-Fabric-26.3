package com.yuushya.modelling.gui.validate;

import java.util.Optional;

public interface ValidateRange<T extends Comparable<T>> extends ValidateSet<T>, StepRange<T>, SliderValueSet<T> {
   default T defaultValue() {
      return this.minInclusive();
   }

   default Optional<T> validateValue(T value) {
      if (value.compareTo(this.minInclusive()) < 0) {
         return Optional.of(this.minInclusive());
      } else {
         return value.compareTo(this.maxInclusive()) > 0 ? Optional.of(this.maxInclusive()) : Optional.of(value);
      }
   }
}
