package com.yuushya.modelling.blockentity.transformData;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.yuushya.modelling.utils.CodecUtils;
import com.yuushya.modelling.utils.YuushyaUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class TransformTextData implements ITransformDataProvider {
   public static final Codec<TransformTextData> TRANSFORM_TEXT_DATA_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            CodecUtils.VECTOR_3D_CODEC.fieldOf("pos").forGetter(data -> data.pos),
            CodecUtils.VECTOR_3F_CODEC.fieldOf("rot").forGetter(data -> data.rot),
            CodecUtils.VECTOR_3F_CODEC.fieldOf("scales").forGetter(data -> data.scales),
            Codec.STRING.listOf().fieldOf("textLines").forGetter(data -> data.textLines),
            Codec.BOOL.fieldOf("isCulled").forGetter(data -> data.isCulled),
            Codec.BOOL.fieldOf("isMirror").forGetter(data -> data.isMirror),
            Codec.BOOL.fieldOf("isShown").forGetter(data -> data.isShown)
         )
         .apply(instance, TransformTextData::new)
   );
   public Vector3d pos = new Vector3d(0.0, 0.0, 0.0);
   public Vector3f rot = new Vector3f(0.0F, 0.0F, 0.0F);
   public Vector3f scales = new Vector3f(1.0F, 1.0F, 1.0F);
   public List<String> textLines = new ArrayList<>();
   public boolean isCulled = false;
   public boolean isMirror = false;
   public boolean isShown = false;

   public TransformTextData() {
   }

   public TransformTextData(Vector3d pos, Vector3f rot, Vector3f scales, List<String> textLines, boolean isCulled, boolean isMirror, boolean isShown) {
      this();
      this.pos.set(pos);
      this.rot.set(rot.x(), rot.y(), rot.z());
      this.scales.set(scales.x(), scales.y(), scales.z());
      this.textLines = new ArrayList<>(textLines);
      this.isCulled = isCulled;
      this.isMirror = isMirror;
      this.isShown = isShown;
   }

   public void set(Vector3d pos, Vector3f rot, Vector3f scales, List<String> textLines, boolean isCulled, boolean isMirror, boolean isShown) {
      this.pos.set(pos);
      this.rot.set(rot.x(), rot.y(), rot.z());
      this.scales.set(scales.x(), scales.y(), scales.z());
      this.textLines = new ArrayList<>(textLines);
      this.isCulled = isCulled;
      this.isMirror = isMirror;
      this.isShown = isShown;
   }

   public void set(TransformTextData old) {
      this.set(old.pos, old.rot, old.scales, old.textLines, old.isCulled, old.isMirror, old.isShown);
   }

   public void set() {
      this.pos.set(0.0, 0.0, 0.0);
      this.rot.set(0.0F, 0.0F, 0.0F);
      this.scales.set(1.0F, 1.0F, 1.0F);
      this.textLines.clear();
      this.isCulled = false;
      this.isMirror = false;
      this.isShown = false;
   }

   public void load(CompoundTag compoundTag) {
      CompoundTag pos = compoundTag.getCompoundOrEmpty("pos");
      CompoundTag rot = compoundTag.getCompoundOrEmpty("rot");
      CompoundTag scales = compoundTag.getCompoundOrEmpty("scales");
      this.pos.set(pos.getDoubleOr("x", 0.0), pos.getDoubleOr("y", 0.0), pos.getDoubleOr("z", 0.0));
      this.rot.set(rot.getFloatOr("x", 0.0F), rot.getFloatOr("y", 0.0F), rot.getFloatOr("z", 0.0F));
      this.scales.set(scales.getFloatOr("x", 1.0F), scales.getFloatOr("y", 1.0F), scales.getFloatOr("z", 1.0F));
      this.isCulled = compoundTag.getBoolean("isCulled").orElse(false);
      this.isMirror = compoundTag.getBoolean("isMirror").orElse(false);
      this.isShown = compoundTag.getBoolean("isShown").orElse(false);
      this.textLines.clear();
      ListTag textListTag = compoundTag.getList("textLines").orElse(new ListTag());

      for (int i = 0; i < textListTag.size(); i++) {
         this.textLines.add(textListTag.getString(i).orElse(""));
      }
   }

   @Override
   public void saveAdditional(CompoundTag compoundTag, Provider registries) {
      compoundTag.put("ShowPos", YuushyaUtils.toListTag(this.pos.x, this.pos.y, this.pos.z));
      compoundTag.put("ShowRotation", YuushyaUtils.toListTag(this.rot.x(), this.rot.y(), this.rot.z()));
      compoundTag.put("ShowScales", YuushyaUtils.toListTag(this.scales.x(), this.scales.y(), this.scales.z()));
      compoundTag.putBoolean("Culled", this.isCulled);
      compoundTag.putBoolean("Mirrored", this.isMirror);
      compoundTag.putBoolean("isShown", this.isShown);
      ListTag textListTag = new ListTag();

      for (String line : this.textLines) {
         textListTag.add(StringTag.valueOf(line));
      }

      compoundTag.put("TextLines", textListTag);
   }

   @Override
   public Vector3d getPosition() {
      return this.pos;
   }

   @Override
   public Vector3f getRotation() {
      return this.rot;
   }

   @Override
   public Vector3f getScale() {
      return this.scales;
   }

   @Override
   public boolean isShown() {
      return this.isShown;
   }

   @Override
   public void setShown(boolean shown) {
      this.isShown = shown;
   }
}
