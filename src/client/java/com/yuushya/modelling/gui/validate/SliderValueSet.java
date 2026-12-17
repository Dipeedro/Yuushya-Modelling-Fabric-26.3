package com.yuushya.modelling.gui.validate;

interface SliderValueSet<T> {
   double toSliderValue(T var1);

   T fromSliderValue(double var1);
}
