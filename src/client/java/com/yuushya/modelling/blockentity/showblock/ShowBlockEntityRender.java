package com.yuushya.modelling.blockentity.showblock;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yuushya.modelling.blockentity.AbstractTransformBlockEntityRender;
import com.yuushya.modelling.blockentity.renderstate.ShowBlockEntityRenderState;
import com.yuushya.modelling.blockentity.transformData.ITransformDataProvider;
import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import com.yuushya.modelling.registries.BlockRegistry;
import com.yuushya.modelling.utils.YuushyaPoseUtils;
import com.yuushya.modelling.utils.YuushyaUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ShowBlockEntityRender extends AbstractTransformBlockEntityRender<ShowBlockEntity, ShowBlockEntityRenderState> {
   private final BlockModelResolver blockModelResolver;

   public ShowBlockEntityRender(Context context) {
      super(context);
      this.blockModelResolver = context.blockModelResolver();
   }

   // Fase 2.2: no 26.3 o BlockStateModel nao recebe mais level/pos (collectParts
   // sem contexto), entao o modelo dinamico do showblock nunca entrava no chunk
   // e o bloco ficava invisivel. O render dos TransformBlockData agora acontece
   // aqui no BER (mesmo caminho do itemblock), sem o pipeline cacheado da fase 5.
   @Override
   public void submit(
      @NotNull ShowBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState
   ) {
      super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
      List<TransformBlockData> transformData = state.transformData;
      List<BlockModelRenderState> blockModels = state.blockModelRenderStates;
      if (transformData == null || blockModels == null || blockModels.size() != transformData.size()) {
         return;
      }
      for (int i = 0; i < transformData.size(); i++) {
         TransformBlockData transformDatum = transformData.get(i);
         if (!transformDatum.isShown) {
            continue;
         }
         if (transformDatum.blockState.is((Block)BlockRegistry.SHOW_BLOCK)) {
            break;
         }
         BlockModelRenderState blockModel = blockModels.get(i);
         if (blockModel == null) {
            continue;
         }
         poseStack.pushPose();
         float f = state.facing.toYRot();
         poseStack.translate(0.5F, 0.5F, 0.5F);
         poseStack.rotate(Axis.YP.rotationDegrees(-f));
         poseStack.translate(-0.5F, -0.5F, -0.5F);
         YuushyaPoseUtils.scale(poseStack, transformDatum.scales);
         YuushyaPoseUtils.translate(poseStack, transformDatum.pos);
         YuushyaPoseUtils.rotate(poseStack, transformDatum.rot);
         blockModel.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
         poseStack.popPose();
      }
   }

   @Override
   public boolean shouldRender(@NotNull ShowBlockEntity blockEntity, @NotNull Vec3 cameraPos) {
      return true;
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return true;
   }

   protected void renderSpecific(
      @NotNull ShowBlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState
   ) {
      List<TransformBlockData> transformData = state.transformData;
      if (state.slot >= 0 && state.slot < transformData.size()) {
         ITransformDataProvider transformBlockData = transformData.get(state.slot);
         this.renderAxes(
            state, poseStack, cameraRenderState, transformBlockData.getPosition(), transformBlockData.getRotation(), transformBlockData.getScale(), true
         );
      }

      if (state.isShowText) {
         TransformBlockData transformDataNow = state.transformData.get(state.slot);
         this.renderTextInfo(state, poseStack, submitNodeCollector, cameraRenderState, transformDataNow);
      }
   }

   public ShowBlockEntityRenderState createRenderState() {
      return new ShowBlockEntityRenderState();
   }

   public void extractRenderState(
      @NotNull ShowBlockEntity blockEntity,
      @NotNull ShowBlockEntityRenderState state,
      float partialTicks,
      Vec3 cameraPosition,
      @Nullable CrumblingOverlay breakProgress
   ) {
      super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
      state.transformData = blockEntity.getTransformData();
      List<BlockModelRenderState> blockModels = new ArrayList<>();
      for (TransformBlockData transformData : state.transformData) {
         BlockModelRenderState blockModelRenderState = new BlockModelRenderState();
         if (transformData.isShown && !transformData.blockState.is((Block)BlockRegistry.SHOW_BLOCK)) {
            this.blockModelResolver.update(blockModelRenderState, transformData.blockState, BlockDisplayContext.create());
         }
         blockModels.add(blockModelRenderState);
      }
      state.blockModelRenderStates = blockModels;
   }

   private void renderTextInfo(
      @NotNull ShowBlockEntityRenderState state,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      CameraRenderState cameraRenderState,
      TransformBlockData transformData
   ) {
      poseStack.pushPose();
      renderTextInfo(
         Component.translatable("block.yuushya.showblock.pos_text")
            .append(
               Component.translatable("block.yuushya.showblock.x", new Object[]{String.format("%05.1f", transformData.pos.x)})
                  .withStyle(ChatFormatting.DARK_RED)
            )
            .append(
               Component.translatable("block.yuushya.showblock.y", new Object[]{String.format("%05.1f", transformData.pos.y)}).withStyle(ChatFormatting.GREEN)
            )
            .append(
               Component.translatable("block.yuushya.showblock.z", new Object[]{String.format("%05.1f", transformData.pos.z)}).withStyle(ChatFormatting.BLUE)
            ),
         0.8F,
         poseStack,
         submitNodeCollector,
         cameraRenderState
      );
      renderTextInfo(
         Component.translatable("block.yuushya.showblock.rot_text")
            .append(
               Component.translatable("block.yuushya.showblock.x", new Object[]{String.format("%05.1f", transformData.rot.x())})
                  .withStyle(ChatFormatting.DARK_RED)
            )
            .append(
               Component.translatable("block.yuushya.showblock.y", new Object[]{String.format("%05.1f", transformData.rot.y())})
                  .withStyle(ChatFormatting.GREEN)
            )
            .append(
               Component.translatable("block.yuushya.showblock.z", new Object[]{String.format("%05.1f", transformData.rot.z())}).withStyle(ChatFormatting.BLUE)
            ),
         0.55F,
         poseStack,
         submitNodeCollector,
         cameraRenderState
      );
      renderTextInfo(
         Component.translatable("block.yuushya.showblock.scale_text", new Object[]{transformData.scales.x()}),
         0.3F,
         poseStack,
         submitNodeCollector,
         cameraRenderState
      );
      float high = 0.3F;

      for (TransformBlockData everyTransformData : state.transformData) {
         int slot = state.transformData.indexOf(everyTransformData);
         Style style = state.slot == slot
            ? Style.EMPTY.withColor(ChatFormatting.GOLD).withBold(true)
            : (everyTransformData.isShown ? Style.EMPTY.withColor(ChatFormatting.WHITE) : Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true));
         Block block = everyTransformData.blockState.getBlock();
         Item item = block.asItem();
         MutableComponent displayName = item == Items.AIR ? block.getName() : item.getName(item.getDefaultInstance()).copy();
         Component component = Component.translatable("block.yuushya.showblock.slot_text", new Object[]{String.format("%2d", slot)})
            .append(displayName.append(Component.literal(YuushyaUtils.getBlockStateProperties(everyTransformData.blockState))).withStyle(style));
         renderTextInfo(component, high -= 0.25F, poseStack, submitNodeCollector, cameraRenderState);
      }

      poseStack.popPose();
   }
}
