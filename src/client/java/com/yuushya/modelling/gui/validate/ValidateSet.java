package com.yuushya.modelling.gui.validate;

import java.util.Optional;

interface ValidateSet<T> {
   Optional<T> validateValue(T var1);

   T defaultValue();
}
