package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de ArrowRendererGrapplingHook (1.7.10): ferro na ponta + cabo
 * segmentado até a mão do jogador (burn conforme fireSpread).
 * NOTA (1.21.1): o cabo é desenhado como o RenderGrappleRope da F4j
 * (BufferBuilder POSITION_COLOR, relativo à flecha); o item da ponta é a
 * cerca/ferro SRG field_150320_F mapeado para IRON_BARS por memória.
 */
public class ArrowRendererGrapplingHook extends ArrowRenderer {
   public ArrowRendererGrapplingHook() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         poseStack.pushPose();
         float f = 0.2F;
         poseStack.scale(f, f, f);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI));
         poseStack.translate(0.0F, 2.1F, 0.0F);
         renderItem(new ItemStack(Blocks.IRON_BARS), poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }

   @Override
   public void preRender(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      this.renderCable(arrow, poseStack, partialTicks, 8349260, 5916470);
   }

   public void renderCable(EntityTrickArrow arrow, PoseStack poseStack, float partialTicks, int color1, int color2) {
      if (arrow.getOwner() instanceof Player shooter) {
         if (arrow instanceof EntityGrappleArrow grappleArrow && !grappleArrow.getIsCableCut()) {
            Minecraft mc = Minecraft.getInstance();
            float f9 = shooter.getAttackAnim(partialTicks);
            float f10 = Mth.sin(Mth.cos(f9) * (float)Math.PI);
            Vec3 vec3 = new Vec3(-0.35, -0.1, 0.35);
            vec3 = rotateAroundX(vec3, -SHRenderHelper.interpolate(shooter.getXRot(), shooter.xRotO) * (float)Math.PI / 180.0F);
            vec3 = rotateAroundY(vec3, -SHRenderHelper.interpolate(shooter.getYRot(), shooter.yRotO) * (float)Math.PI / 180.0F);
            vec3 = rotateAroundY(vec3, f10 * 0.5F);
            double entityPosX = Mth.lerp(partialTicks, arrow.xo, arrow.getX());
            double entityPosY = Mth.lerp(partialTicks, arrow.yo, arrow.getY());
            double entityPosZ = Mth.lerp(partialTicks, arrow.zo, arrow.getZ());
            double playerPosX = Mth.lerp(partialTicks, shooter.xo, shooter.getX()) + vec3.x;
            double playerPosY = Mth.lerp(partialTicks, shooter.yo, shooter.getY()) + vec3.y;
            double playerPosZ = Mth.lerp(partialTicks, shooter.zo, shooter.getZ()) + vec3.z;
            if (!mc.options.getCameraType().isFirstPerson() || shooter != mc.player) {
               float renderYawOffset = SHRenderHelper.interpolate(shooter.yBodyRot, shooter.yBodyRotO) * (float)Math.PI / 180.0F;
               double side = 0.3;
               double forward = 0.3;
               double yOffset = (shooter == mc.player ? 0.0 : shooter.getEyeHeight()) - 0.3;
               double d = Mth.sin(renderYawOffset);
               double d1 = Mth.cos(renderYawOffset);
               playerPosX = Mth.lerp(partialTicks, shooter.xo, shooter.getX()) - d1 * side - d * forward;
               playerPosY = Mth.lerp(partialTicks, shooter.yo, shooter.getY()) + yOffset - 0.45;
               playerPosZ = Mth.lerp(partialTicks, shooter.zo, shooter.getZ()) - d * side + d1 * forward;
            }

            Vec3 dst = new Vec3(playerPosX - entityPosX, playerPosY - entityPosY, playerPosZ - entityPosZ);
            double width = 0.020833334F;
            double length = dst.length();
            int segments = 24;
            poseStack.pushPose();
            faceVec(poseStack, Vec3.ZERO, dst);
            Vec3 vecColor1 = SHRenderHelper.getColorFromHex(color1);
            Vec3 vecColor2 = SHRenderHelper.getColorFromHex(color2);
            RenderSystem.disableCull();

            for (int i = 0; i < segments; i++) {
               double segmentLength = length / segments;
               double start = i * segmentLength;
               double end = i * segmentLength + segmentLength;
               float burn = Mth.clamp(1.0F - (1.0F - (float)i / segments) * grappleArrow.fireSpread * segments, 0.0F, 1.0F);
               Vec3 color = (i % 2 == 0 ? vecColor1 : vecColor2).scale(burn);
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
               v(buffer, poseStack, color, width, width, end);
               v(buffer, poseStack, color, width, width, start);
               v(buffer, poseStack, color, -width, width, start);
               v(buffer, poseStack, color, -width, width, end);
               v(buffer, poseStack, color, -width, -width, start);
               v(buffer, poseStack, color, width, -width, start);
               v(buffer, poseStack, color, width, -width, end);
               v(buffer, poseStack, color, -width, -width, end);
               v(buffer, poseStack, color, -width, width, start);
               v(buffer, poseStack, color, -width, -width, start);
               v(buffer, poseStack, color, -width, -width, end);
               v(buffer, poseStack, color, -width, width, end);
               v(buffer, poseStack, color, width, -width, start);
               v(buffer, poseStack, color, width, width, start);
               v(buffer, poseStack, color, width, width, end);
               v(buffer, poseStack, color, width, -width, end);
               if (i == segments - 1) {
                  v(buffer, poseStack, color, width, -width, end);
                  v(buffer, poseStack, color, width, width, end);
                  v(buffer, poseStack, color, -width, width, end);
                  v(buffer, poseStack, color, -width, -width, end);
               } else if (i == 0) {
                  v(buffer, poseStack, color, -width, width, start);
                  v(buffer, poseStack, color, width, width, start);
                  v(buffer, poseStack, color, width, -width, start);
                  v(buffer, poseStack, color, -width, -width, start);
               }

               BufferUploader.drawWithShader(buffer.build());
            }

            RenderSystem.enableCull();
            poseStack.popPose();
         }
      }
   }

   private static void v(BufferBuilder buffer, PoseStack poseStack, Vec3 color, double x, double y, double z) {
      buffer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z).setColor((float)color.x, (float)color.y, (float)color.z, 1.0F);
   }

   private static void faceVec(PoseStack poseStack, Vec3 src, Vec3 dst) {
      double x = dst.x - src.x;
      double y = dst.y - src.y;
      double z = dst.z - src.z;
      double diff = Math.sqrt(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      poseStack.mulPose(new Quaternionf().rotateY(-yaw * Mth.DEG_TO_RAD));
      poseStack.mulPose(new Quaternionf().rotateX(pitch * Mth.DEG_TO_RAD));
   }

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
}
