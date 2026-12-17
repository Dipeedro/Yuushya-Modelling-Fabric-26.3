package com.yuushya.modelling.gui.validate;

interface Range<T extends Comparable<T>> {
   T minInclusive();

   T maxInclusive();
}
