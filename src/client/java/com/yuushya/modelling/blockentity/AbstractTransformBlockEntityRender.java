package com.yuushya.modelling.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.yuushya.modelling.blockentity.renderstate.AbstractTransformBlockEntityRenderState;
import com.yuushya.modelling.utils.YuushyaPoseUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

public abstract class AbstractTransformBlockEntityRender<T extends AbstractTransformBlockEntity, V extends AbstractTransformBlockEntityRenderState>
   implements BlockEntityRenderer<T, V> {
   public static final Vector3d MIDDLE = new Vector3d(8.0, 8.0, 8.0);
   public static final Vector3d _MIDDLE = new Vector3d(-8.0, -8.0, -8.0);
   protected final Font font;
   protected final BlockEntityRenderDispatcher blockEntityRenderDispatcher;

   public AbstractTransformBlockEntityRender(Context context) {
      this.font = context.font();
      this.blockEntityRenderDispatcher = context.blockEntityRenderDispatcher();
   }

   public static void renderTextInfo(
      Component component, float high, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState
   ) {
      poseStack.pushPose();
      Quaternionf quaternion = new Quaternionf()
         .rotationYXZ((float) (-Math.PI / 180.0) * cameraRenderState.yRot, (float) (Math.PI / 180.0) * cameraRenderState.xRot, 0.0F);
      poseStack.rotate(quaternion);
      poseStack.translate(2.0F, 2.0F + high, 1.0F);
      poseStack.scale(-0.025F, -0.025F, 0.025F);
      float g = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
      int backgroundColor = (int)(g * 255.0F) << 24;
      submitNodeCollector.submitText(
         poseStack, 0.0F, 0.0F, component.getVisualOrderText(), false, DisplayMode.SEE_THROUGH, 15728880, backgroundColor, 15728880, 0
      );
      poseStack.popPose();
   }

   public void extractRenderState(T blockEntity, @NotNull V state, float partialTicks, Vec3 cameraPosition, @Nullable CrumblingOverlay breakProgress) {
      BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
      state.isShowFrame = blockEntity.isShowFrame();
      state.isShowText = blockEntity.isShowText();
      state.isShowAxis = blockEntity.isShowAxis();
      state.slot = blockEntity.slot;
      state.highlightedAxis = blockEntity.getHighlightedAxis();
      state.facing = (Direction)blockEntity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
   }

   public void submit(@NotNull V state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState) {
      if (state.isShowFrame) {
         Gizmos.cuboid(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0).move(state.blockPos), GizmoStyle.stroke(ARGB.colorFromFloat(1.0F, 0.9F, 0.9F, 0.9F)), true);
      }

      if (state.isShowAxis) {
         this.renderSpecific(state, poseStack, submitNodeCollector, cameraRenderState);
      }
   }

   protected void renderAxes(
      @NotNull V state, PoseStack poseStack, CameraRenderState cameraRenderState, Vector3d pos, Vector3f rot, Vector3f scales, boolean showRotAxis
   ) {
      poseStack.pushPose();
      BlockPos blockPos = state.blockPos;
      poseStack.translate(blockPos.getX(), blockPos.getY(), blockPos.getZ());
      float f = state.facing.toYRot();
      poseStack.translate(0.5F, 0.5F, 0.5F);
      poseStack.rotate(Axis.YP.rotationDegrees(-f));
      poseStack.translate(-0.5F, -0.5F, -0.5F);
      YuushyaPoseUtils.translateAfterScale(poseStack, pos, scales);
      YuushyaPoseUtils.translate(poseStack, MIDDLE);
      int redX = 1692817990;
      int greenY = 1688263770;
      int blueZ = 1683666140;
      if (state.highlightedAxis != null) {
         switch (state.highlightedAxis) {
            case X:
               redX = -1680826;
               break;
            case Y:
               greenY = -6235046;
               break;
            case Z:
               blueZ = -10832676;
         }
      }

      Matrix4f poseMatrix = poseStack.last().pose();
      Vector4f origin = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
      origin.mul(poseMatrix);
      Vector4f zStart = new Vector4f(0.0F, 0.0F, -1.5F, 1.0F);
      Vector4f zEnd = new Vector4f(0.0F, 0.0F, 1.5F, 1.0F);
      if (showRotAxis) {
         zStart.rotateAxis(rot.z() * (float) (Math.PI / 180.0), 0.0F, 0.0F, 1.0F);
         zEnd.rotateAxis(rot.z() * (float) (Math.PI / 180.0), 0.0F, 0.0F, 1.0F);
      }

      zStart.mul(poseMatrix);
      zEnd.mul(poseMatrix);
      Vector4f yStart = new Vector4f(0.0F, -1.5F, 0.0F, 1.0F);
      Vector4f yEnd = new Vector4f(0.0F, 1.5F, 0.0F, 1.0F);
      if (showRotAxis) {
         yStart.rotateAxis(rot.z() * (float) (Math.PI / 180.0), 0.0F, 0.0F, 1.0F);
         yEnd.rotateAxis(rot.z() * (float) (Math.PI / 180.0), 0.0F, 0.0F, 1.0F);
      }

      if (showRotAxis) {
         yStart.rotateAxis(rot.y() * (float) (Math.PI / 180.0), 0.0F, 1.0F, 0.0F);
         yEnd.rotateAxis(rot.y() * (float) (Math.PI / 180.0), 0.0F, 1.0F, 0.0F);
      }

      yStart.mul(poseMatrix);
      yEnd.mul(poseMatrix);
      Vector4f xStart = new Vector4f(-1.5F, 0.0F, 0.0F, 1.0F);
      Vector4f xEnd = new Vector4f(1.5F, 0.0F, 0.0F, 1.0F);
      if (showRotAxis) {
         xStart.rotateAxis(rot.z() * (float) (Math.PI / 180.0), 0.0F, 0.0F, 1.0F);
         xEnd.rotateAxis(rot.z() * (float) (Math.PI / 180.0), 0.0F, 0.0F, 1.0F);
      }

      if (showRotAxis) {
         xStart.rotateAxis(rot.y() * (float) (Math.PI / 180.0), 0.0F, 1.0F, 0.0F);
         xEnd.rotateAxis(rot.y() * (float) (Math.PI / 180.0), 0.0F, 1.0F, 0.0F);
      }

      if (showRotAxis) {
         xStart.rotateAxis(rot.x() * (float) (Math.PI / 180.0), 1.0F, 0.0F, 0.0F);
         xEnd.rotateAxis(rot.x() * (float) (Math.PI / 180.0), 1.0F, 0.0F, 0.0F);
      }

      xStart.mul(poseMatrix);
      xEnd.mul(poseMatrix);
      Gizmos.line(new Vec3(origin.x(), origin.y(), origin.z()), new Vec3(zEnd.x(), zEnd.y(), zEnd.z()), blueZ, 8.0F);
      Gizmos.line(new Vec3(origin.x(), origin.y(), origin.z()), new Vec3(yEnd.x(), yEnd.y(), yEnd.z()), greenY, 8.0F);
      Gizmos.line(new Vec3(origin.x(), origin.y(), origin.z()), new Vec3(xEnd.x(), xEnd.y(), xEnd.z()), redX, 8.0F);
      poseStack.popPose();
   }

   protected abstract void renderSpecific(@NotNull V var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4);
}
