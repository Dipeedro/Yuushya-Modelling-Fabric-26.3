package com.yuushya.modelling.blockentity.showblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.serialization.MapCodec;
import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.blockentity.renderstate.ShowBlockEntityRenderState;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.registries.BlockRegistry;
import com.yuushya.modelling.utils.YuushyaPoseUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer.BakingContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Brightness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ShowBlockModelSpecialRenderer implements SpecialModelRenderer<ShowBlockEntityRenderState> {
   public static final Identifier SHOW_BLOCK_MODEL_RENDERER = Identifier.fromNamespaceAndPath("yuushya", "showblock");
   public static final Identifier SHOW_BLOCK_MODEL_TEXTURE = Identifier.fromNamespaceAndPath("yuushya", "textures/block/show_block.png");
   public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();

   private static void renderQuad(
      Pose pose,
      VertexConsumer builder,
      float x0,
      float y0,
      float z0,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3,
      float nx,
      float ny,
      float nz
   ) {
      addVertex(pose, builder, x0, y0, z0, nx, ny, nz, 0.0F, 0.0F);
      addVertex(pose, builder, x1, y1, z1, nx, ny, nz, 1.0F, 0.0F);
      addVertex(pose, builder, x2, y2, z2, nx, ny, nz, 1.0F, 1.0F);
      addVertex(pose, builder, x3, y3, z3, nx, ny, nz, 0.0F, 1.0F);
   }

   public static void renderCube(Pose pose, VertexConsumer builder) {
      float x0 = 0.0F;
      float y0 = 0.0F;
      float z0 = 0.0F;
      float x1 = 1.0F;
      float y1 = 1.0F;
      float z1 = 1.0F;
      renderQuad(pose, builder, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0.0F, 0.0F, -1.0F);
      renderQuad(pose, builder, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0.0F, 0.0F, 1.0F);
      renderQuad(pose, builder, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1.0F, 0.0F, 0.0F);
      renderQuad(pose, builder, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1.0F, 0.0F, 0.0F);
      renderQuad(pose, builder, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, 0.0F, 1.0F, 0.0F);
   }

   private static void addVertex(Pose pose, VertexConsumer builder, float x, float y, float z, float nx, float ny, float nz, float u, float v) {
      builder.addVertex(pose, x, y, z)
         .setColor(-1)
         .setUv(u, v)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(Brightness.FULL_BRIGHT.pack())
         .setNormal(pose, nx, ny, nz);
   }

   public void submit(
      @Nullable ShowBlockEntityRenderState state,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int lightCoords,
      int overlayCoords,
      boolean hasFoil,
      int outlineColor
   ) {
      if (state != null) {
         List<TransformBlockData> transformData = state.transformData;
         List<BlockModelRenderState> blockModels = state.blockModelRenderStates;
         if (transformData == null || transformData.isEmpty() || blockModels == null || blockModels.size() != transformData.size()) {
            return;
         }

         for (int i = 0; i < transformData.size(); i++) {
            TransformBlockData transformDatum = transformData.get(i);
            if (transformDatum.isShown) {
               if (transformDatum.blockState.is((Block)BlockRegistry.SHOW_BLOCK)) {
                  break;
               }

               BlockModelRenderState blockModel = blockModels.get(i);
               if (blockModel != null) {
                  poseStack.pushPose();
                  YuushyaPoseUtils.scale(poseStack, transformDatum.scales);
                  YuushyaPoseUtils.translate(poseStack, transformDatum.pos);
                  YuushyaPoseUtils.rotate(poseStack, transformDatum.rot);
                  blockModel.submit(poseStack, submitNodeCollector, lightCoords, overlayCoords, outlineColor);
                  poseStack.popPose();
               }
            }
         }
      } else {
         submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.itemCutout(SHOW_BLOCK_MODEL_TEXTURE), ShowBlockModelSpecialRenderer::renderCube);
      }
   }

   public void getExtents(Consumer<Vector3fc> consumer) {
      consumer.accept(new Vector3f(10.0F, 10.0F, 10.0F));
      consumer.accept(new Vector3f(-10.0F, -10.0F, -10.0F));
   }

   public @Nullable ShowBlockEntityRenderState extractArgument(ItemStack itemStack) {
      TypedEntityData<BlockEntityType<?>> blockEntityTypeTypedEntityData = (TypedEntityData<BlockEntityType<?>>)itemStack.get(DataComponents.BLOCK_ENTITY_DATA);
      if (blockEntityTypeTypedEntityData != null) {
         CompoundTag compoundTag = blockEntityTypeTypedEntityData.copyTagWithoutId();
         List<TransformBlockData> transformDataList = new ArrayList<>();
         compoundTag.getList("transformData")
            .ifPresent(
               listTag -> {
                  for (Tag tag : listTag) {
                     TransformBlockData.TRANSFORM_BLOCK_DATA_CODEC
                        .decode(NbtOps.INSTANCE, tag)
                        .resultOrPartial(error -> Yuushya.LOG_LOGGER.warn("Failed to decode ShowBlock transform data: {}", error))
                        .ifPresent(pair -> transformDataList.add((TransformBlockData)pair.getFirst()));
                  }
               }
            );
         if (transformDataList.isEmpty()) {
            return null;
         } else {
            ShowBlockEntityRenderState state = new ShowBlockEntityRenderState();
            state.transformData = transformDataList;
            Minecraft minecraft = Minecraft.getInstance();
            BlockModelResolver blockModelResolver = new BlockModelResolver(minecraft.getModelManager());
            List<BlockModelRenderState> blockModels = new ArrayList<>();

            for (TransformBlockData transformData : transformDataList) {
               BlockModelRenderState blockModelRenderState = new BlockModelRenderState();
               if (transformData.isShown && !transformData.blockState.is((Block)BlockRegistry.SHOW_BLOCK)) {
                  blockModelResolver.update(blockModelRenderState, transformData.blockState, BLOCK_DISPLAY_CONTEXT);
               }

               blockModels.add(blockModelRenderState);
            }

            state.blockModelRenderStates = blockModels;
            return state;
         }
      } else {
         return null;
      }
   }

   public record Unbaked() implements net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<ShowBlockEntityRenderState> {
      public static final MapCodec<ShowBlockModelSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new ShowBlockModelSpecialRenderer.Unbaked());

      public @NonNull SpecialModelRenderer<ShowBlockEntityRenderState> bake(@NonNull BakingContext bakingContext) {
         return new ShowBlockModelSpecialRenderer();
      }

      public @NonNull MapCodec<? extends net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<ShowBlockEntityRenderState>> type() {
         return MAP_CODEC;
      }
   }
}
