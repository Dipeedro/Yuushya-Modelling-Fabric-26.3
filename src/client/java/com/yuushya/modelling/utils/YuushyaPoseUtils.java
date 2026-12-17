package com.yuushya.modelling.utils;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Vector3d;
import org.joml.Vector3f;

public class YuushyaPoseUtils {
   public static int vertexSize() {
      return DefaultVertexFormat.BLOCK.getVertexSize() / 4;
   }

   public static void scale(PoseStack arg, Vector3f scales) {
      if (scales.x() != 1.0F || scales.y() != 1.0F || scales.z() != 1.0F) {
         arg.translate(0.5, 0.5, 0.5);
         arg.scale(scales.x(), scales.y(), scales.z());
         arg.translate(-0.5, -0.5, -0.5);
      }
   }

   public static void translateAfterScale(PoseStack arg, Vector3d pos, Vector3f scales) {
      if (pos.x != 0.0 || pos.y != 0.0 || pos.z != 0.0) {
         arg.translate(pos.x * scales.x() / 16.0, pos.y * scales.y() / 16.0, pos.z * scales.z() / 16.0);
      }
   }

   public static void translate(PoseStack arg, Vector3d pos) {
      if (pos.x != 0.0 || pos.y != 0.0 || pos.z != 0.0) {
         arg.translate(pos.x / 16.0, pos.y / 16.0, pos.z / 16.0);
      }
   }

   public static void rotate(PoseStack arg, Vector3f rot) {
      float roll = rot.z();
      float yaw = rot.y();
      float pitch = rot.x();
      if (roll != 0.0F || yaw != 0.0F || pitch != 0.0F) {
         arg.translate(0.5, 0.5, 0.5);
         if (roll != 0.0F) {
            arg.rotate(Axis.ZP.rotationDegrees(roll));
         }

         if (yaw != 0.0F) {
            arg.rotate(Axis.YP.rotationDegrees(yaw));
         }

         if (pitch != 0.0F) {
            arg.rotate(Axis.XP.rotationDegrees(pitch));
         }

         arg.translate(-0.5, -0.5, -0.5);
      }
   }

}
