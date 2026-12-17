package com.yuushya.modelling.blockentity.showblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.registries.BlockRegistry;
import com.yuushya.modelling.utils.BakedQuadModel;
import com.yuushya.modelling.utils.YuushyaPoseUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.NonNull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialFlags;
import net.minecraft.client.resources.model.sprite.Material.Baked;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;

public class ShowBlockModel implements BlockStateModel {
   public void collectParts(@NotNull RandomSource random, @NotNull List<BlockStateModelPart> output) {
   }

   public @NonNull Baked particleMaterial() {
      return new Baked(
         Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(Identifier.fromNamespaceAndPath("yuushya", "block/pt")), false
      );
   }

   @MaterialFlags
   public int materialFlags() {
      return 0;
   }

   public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
      BlockEntity blockEntity = level.getBlockEntity(pos);
      Direction facing = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
         ? (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)
         : Direction.NORTH;
      if (blockEntity instanceof ShowBlockEntity showBlockEntity) {
         List<TransformBlockData> transformDatum = showBlockEntity.getTransformData();
         BlockStateModelSet blockModelSet = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
         ArrayList<Direction> directions = new ArrayList<>(Arrays.asList(Direction.values()));
         directions.add(null);
         float f = facing.toYRot();
         PoseStack stack = new PoseStack();
         stack.translate(0.5F, 0.5F, 0.5F);
         stack.rotate(Axis.YP.rotationDegrees(-f));
         stack.translate(-0.5F, -0.5F, -0.5F);

         for (TransformBlockData transformData : transformDatum) {
            if (transformData.isShown) {
               BlockState blockState = transformData.blockState;
               if (blockState.is((Block)BlockRegistry.SHOW_BLOCK)) {
                  break;
               }

               BlockStateModel blockStateModel = blockModelSet.get(blockState);
               List<BlockStateModelPart> newParts = new ArrayList<>();
               blockStateModel.collectParts(random, newParts);
               List<BakedQuad> blockModelQuads = new ArrayList<>();
               List<BakedQuad> newQuads = new ArrayList<>();
               newParts.forEach(modelPart -> directions.forEach(direction -> blockModelQuads.addAll(modelPart.getQuads(direction))));

               for (BakedQuad bakedQuad : blockModelQuads) {
                  stack.pushPose();
                  YuushyaPoseUtils.scale(stack, transformData.scales);
                  YuushyaPoseUtils.translate(stack, transformData.pos);
                  YuushyaPoseUtils.rotate(stack, transformData.rot);
                  Vector3fc[] vector4fs = new Vector3fc[4];

                  for (int i = 0; i < 4; i++) {
                     Vector3fc position = bakedQuad.position(i);
                     Vector4f vector4f = new Vector4f(position.x(), position.y(), position.z(), 1.0F);
                     stack.last().pose().transform(vector4f);
                     vector4fs[i] = new Vector3f(vector4f.x(), vector4f.y(), vector4f.z());
                  }

                  stack.popPose();
                  newQuads.add(
                     new BakedQuad(
                        vector4fs[0],
                        vector4fs[1],
                        vector4fs[2],
                        vector4fs[3],
                        bakedQuad.packedUV0(),
                        bakedQuad.packedUV1(),
                        bakedQuad.packedUV2(),
                        bakedQuad.packedUV3(),
                        bakedQuad.direction(),
                        bakedQuad.materialInfo()
                     )
                  );
               }

               int materialFlags = BakedQuadModel.computeMaterialFlags(newQuads);
               parts.add(new BakedQuadModel(newQuads, true, blockStateModel.particleMaterial(), materialFlags));
            }
         }
      }
   }
}
