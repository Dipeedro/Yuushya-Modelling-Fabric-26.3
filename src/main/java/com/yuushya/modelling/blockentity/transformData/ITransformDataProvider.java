package com.yuushya.modelling.blockentity.transformData;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import org.joml.Vector3d;
import org.joml.Vector3f;

public interface ITransformDataProvider {
   Vector3d getPosition();

   Vector3f getRotation();

   Vector3f getScale();

   boolean isShown();

   void setShown(boolean var1);

   void saveAdditional(CompoundTag var1, Provider var2);
}
