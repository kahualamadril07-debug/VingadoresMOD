package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de ArrowRendererPhantom (1.7.10): matéria quântica + espirais.
 * NOTA (1.21.1): o lineWidth 10 do GL não tem equivalente no BufferBuilder
 * (linhas de 1px); o campo 70175_ag do original (flecha no chão) vira
 * onGround().
 */
public class ArrowRendererPhantom extends ArrowRenderer {
   public ArrowRendererPhantom() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      poseStack.pushPose();
      float f = 0.1F;
      poseStack.translate(0.0F, -0.625F, 0.0F);
      poseStack.scale(f, f, f);
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(90.0F)));

      for (int i = 0; i < 3; i++) {
         poseStack.translate(1.0F, 0.0F, 0.0F);
         renderItem(new ItemStack(ModBlocks.unstableQuantumMatter), poseStack, bufferSource, packedLight);
      }

      if (!inQuiver) {
         float ticks = arrow.tickCount + partialTicks;
         float offset = ticks * 2.0F;
         float angleIncr = 10.0F;
         float range = (5.0F + (1.0F - Mth.sin(ticks / 10.0F))) / 6.0F;
         float color = Mth.sin(ticks / 10.0F);
         if (arrow.onGround()) {
            offset += arrow.getId() * 100 % 1000;
         }

         poseStack.translate(-1.0F, 0.0F, 0.0F);
         VertexConsumer consumer = bufferSource.getBuffer(RenderType.lineStrip());
         int cr = 54 + (int)(color * 25.0F);

         for (int i = 0; i < 3; i++) {
            for (int j = 0; j <= Mth.floor(360.0F / angleIncr); j++) {
               Vec3 vec = new Vec3(0.0, range, 0.0);
               float pitch = j * angleIncr + offset;
               float yaw = i * 120 + offset;
               float roll = i * 120 + offset;
               vec = rotateAroundX(vec, -pitch * (float)Math.PI / 180.0F);
               vec = rotateAroundY(vec, -yaw * (float)Math.PI / 180.0F);
               vec = rotateAroundZ(vec, -roll * (float)Math.PI / 180.0F);
               consumer.addVertex(poseStack.last().pose(), (float)vec.x, (float)vec.y, (float)vec.z).setColor(cr, 84, 181, 255);
            }
         }
      }

      poseStack.popPose();
   }

   // fiéis: rotações do Vec3 1.7.10 (fórmulas literais)
   private static Vec3 rotateAroundX(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.y * d1 + v.z * d2;
      double d4 = v.z * d1 - v.y * d2;
      return new Vec3(v.x, d4, d3);
   }

   private static Vec3 rotateAroundY(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.x * d1 + v.z * d2;
      double d4 = v.z * d1 - v.x * d2;
      return new Vec3(d4, v.y, d3);
   }

   private static Vec3 rotateAroundZ(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.x * d1 + v.y * d2;
      double d4 = v.y * d1 - v.x * d2;
      return new Vec3(d3, d4, v.z);
   }
}
