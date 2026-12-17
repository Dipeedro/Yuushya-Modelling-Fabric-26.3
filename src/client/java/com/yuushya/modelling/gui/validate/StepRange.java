package com.yuushya.modelling.gui.validate;

interface StepRange<T extends Comparable<T>> extends Range<T> {
   void setStep(T var1);

   T getStep();
}
