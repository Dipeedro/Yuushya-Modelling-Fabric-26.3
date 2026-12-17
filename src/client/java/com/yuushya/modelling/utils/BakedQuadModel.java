package com.yuushya.modelling.utils;

import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class BakedQuadModel implements BlockStateModelPart {
   final List<BakedQuad> quads;
   final boolean useAmbientOcclusion;
   final Baked particleMaterial;
   final int materialFlags;

   public BakedQuadModel(List<BakedQuad> quads, boolean useAmbientOcclusion, Baked particleMaterial, int materialFlags) {
      this.quads = quads;
      this.useAmbientOcclusion = useAmbientOcclusion;
      this.particleMaterial = particleMaterial;
      this.materialFlags = materialFlags;
   }

   @NotNull
   public List<BakedQuad> getQuads(@Nullable Direction direction) {
      return this.quads;
   }

   public boolean useAmbientOcclusion() {
      return this.useAmbientOcclusion;
   }

   public Baked particleMaterial() {
      return this.particleMaterial;
   }

   @MaterialFlags
   public int materialFlags() {
      return this.materialFlags;
   }

   @MaterialFlags
   public static int computeMaterialFlags(List<BakedQuad> quads) {
      int flags = 0;

      for (BakedQuad quad : quads) {
         flags |= quad.materialInfo().flags();
      }

      return flags;
   }
}
