package com.yuushya.modelling.blockentity.textblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import com.yuushya.modelling.blockentity.renderstate.TextBlockEntityRenderState;
import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import com.yuushya.modelling.utils.DeprecatedMethod;
import com.yuushya.modelling.utils.YuushyaPoseUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer.BakingContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Brightness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class TextModelSpecialRenderer implements SpecialModelRenderer<TextBlockEntityRenderState> {
   public static final Identifier TEXT_MODEL_RENDERER = Identifier.fromNamespaceAndPath("yuushya", "textblock");
   public static final Identifier TEXT_MODEL_TEXTURE = Identifier.fromNamespaceAndPath("yuushya", "textures/block/text_block.png");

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
      @Nullable TextBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, int i1, boolean b, int i2
   ) {
      if (state != null) {
         List<TransformTextData> transformData = state.transformData;
         List<MutableComponent> textComponents = state.textComponents;
         if (transformData.isEmpty() || textComponents == null || textComponents.size() != transformData.size()) {
            return;
         }

         for (int k = 0; k < transformData.size(); k++) {
            TransformTextData transformDatum = transformData.get(k);
            MutableComponent mutableComponent = textComponents.get(k);
            poseStack.pushPose();
            poseStack.translate(0.0, 1.0, 0.0);
            TextBlockEntityRender.scale(poseStack, transformDatum.scales);
            YuushyaPoseUtils.translate(poseStack, transformDatum.pos);
            TextBlockEntityRender.rotate(poseStack, transformDatum.rot);
            poseStack.rotate(Axis.XP.rotationDegrees(180.0F));
            poseStack.scale(0.1F, 0.1F, 0.1F);
            boolean isCulled = transformDatum.isCulled;
            boolean isMirror = transformDatum.isMirror;
            submitNodeCollector.submitText(poseStack, 0.0F, 0.0F, mutableComponent.getVisualOrderText(), false, DisplayMode.NORMAL, state.lightCoords, -1, 0, 0);
            if (!isCulled) {
               poseStack.rotate(Axis.YP.rotationDegrees(180.0F));
               Font font = Minecraft.getInstance().font;
               poseStack.translate(-font.width(mutableComponent), 0.0, 0.0);
               submitNodeCollector.submitText(
                  poseStack, 0.0F, 0.0F, mutableComponent.getVisualOrderText(), false, DisplayMode.NORMAL, state.lightCoords, -1, 0, 0
               );
            }

            poseStack.popPose();
         }
      } else {
         submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.itemCutout(TEXT_MODEL_TEXTURE), TextModelSpecialRenderer::renderCube);
      }
   }

   public void getExtents(Consumer<Vector3fc> consumer) {
      consumer.accept(new Vector3f(10.0F, 10.0F, 10.0F));
      consumer.accept(new Vector3f(-10.0F, -10.0F, -10.0F));
   }

   public @Nullable TextBlockEntityRenderState extractArgument(ItemStack itemStack) {
      TypedEntityData<BlockEntityType<?>> blockEntityTypeTypedEntityData = (TypedEntityData<BlockEntityType<?>>)itemStack.get(DataComponents.BLOCK_ENTITY_DATA);
      if (blockEntityTypeTypedEntityData != null) {
         CompoundTag compoundTag = blockEntityTypeTypedEntityData.copyTagWithoutId();
         List<TransformTextData> transformDataList = new ArrayList<>();
         compoundTag.getList("transformData").ifPresent(listTag -> listTag.forEach(tag -> {
            if (tag instanceof CompoundTag transformDataTag) {
               TransformTextData transformTextData = new TransformTextData();
               transformTextData.load(transformDataTag);
               transformDataList.add(transformTextData);
            }
         }));
         if (transformDataList.isEmpty()) {
            return null;
         } else {
            TextBlockEntityRenderState state = new TextBlockEntityRenderState();
            state.transformData = transformDataList;
            Minecraft minecraft = Minecraft.getInstance();
            ClientLevel clientLevel = minecraft.level;
            ArrayList<MutableComponent> components = new ArrayList<>();

            for (TransformTextData transformData : state.transformData) {
               List<String> textLines = transformData.textLines;
               String cacheKey = String.join("", textLines);
               MutableComponent mutableComponent = TextBlockEntityRender.componentCacheMap.get(cacheKey);
               if (mutableComponent == null) {
                  MutableComponent tempComp = Component.empty();
                  textLines.forEach(line -> {
                     MutableComponent lineComponent = DeprecatedMethod.fromJson(line, clientLevel.registryAccess());
                     if (lineComponent != null) {
                        tempComp.append(lineComponent);
                     }
                  });
                  mutableComponent = tempComp;
                  TextBlockEntityRender.componentCacheMap.put(cacheKey, tempComp);
               }

               components.add(mutableComponent);
            }

            state.textComponents = List.copyOf(components);
            return state;
         }
      } else {
         return null;
      }
   }

   public record Unbaked() implements net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<TextBlockEntityRenderState> {
      public static final MapCodec<TextModelSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(new TextModelSpecialRenderer.Unbaked());

      public @NonNull SpecialModelRenderer<TextBlockEntityRenderState> bake(@NonNull BakingContext bakingContext) {
         return new TextModelSpecialRenderer();
      }

      public @NonNull MapCodec<? extends net.minecraft.client.renderer.special.SpecialModelRenderer.Unbaked<TextBlockEntityRenderState>> type() {
         return MAP_CODEC;
      }
   }
}
