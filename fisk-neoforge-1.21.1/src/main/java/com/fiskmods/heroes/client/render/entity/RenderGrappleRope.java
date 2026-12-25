package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.common.entity.EntityGrappleRope;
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
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderGrappleRope (1.7.10): cabo segmentado do gancho entre
 * jogador e alvo, alternando as duas cores.
 * NOTA (1.21.1): Tessellator vira BufferBuilder POSITION_COLOR por segmento;
 * os disables de textura/cull do GL imediato não se aplicam ao formato colorido.
 */
public class RenderGrappleRope extends EntityRenderer<EntityGrappleRope> {
   public RenderGrappleRope(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(EntityGrappleRope cable, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      this.renderCable(cable, partialTicks, poseStack);
   }

   public void renderCable(EntityGrappleRope cable, float partialTicks, PoseStack poseStack) {
      Player player = cable.player;
      LivingEntity entity = cable.entity;
      if (cable.isAlive() && player != null) {
         Minecraft mc = Minecraft.getInstance();
         float f9 = player.getAttackAnim(partialTicks);
         float f10 = Mth.sin(Mth.cos(f9) * (float)Math.PI);
         Vec3 vec3 = new Vec3(-0.35, -0.1, 0.35);
         vec3 = rotateAroundX(vec3, -SHRenderHelper.interpolate(player.getXRot(), player.xRotO) * (float)Math.PI / 180.0F);
         vec3 = rotateAroundY(vec3, -SHRenderHelper.interpolate(player.getYRot(), player.yRotO) * (float)Math.PI / 180.0F);
         vec3 = rotateAroundY(vec3, f10 * 0.5F);
         double entityPosX = Mth.lerp(partialTicks, entity.xo, entity.getX());
         double entityPosY = Mth.lerp(partialTicks, entity.yo, entity.getY()) + entity.getBbHeight() / 2.0F - (entity == mc.player ? 1.62F : 0.0F);
         double entityPosZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
         double playerPosX = Mth.lerp(partialTicks, player.xo, player.getX()) + vec3.x;
         double playerPosY = Mth.lerp(partialTicks, player.yo, player.getY()) + vec3.y;
         double playerPosZ = Mth.lerp(partialTicks, player.zo, player.getZ()) + vec3.z;
         if (!mc.options.getCameraType().isFirstPerson() || player != mc.player) {
            float renderYawOffset = SHRenderHelper.interpolate(player.yBodyRot, player.yBodyRotO) * (float)Math.PI / 180.0F;
            double side = 0.3;
            double forward = 0.3;
            double yOffset = (player == mc.player ? 0.0 : player.getEyeHeight()) - 0.3;
            double d = Mth.sin(renderYawOffset);
            double d1 = Mth.cos(renderYawOffset);
            playerPosX = Mth.lerp(partialTicks, player.xo, player.getX()) - d1 * side - d * forward;
            playerPosY = Mth.lerp(partialTicks, player.yo, player.getY()) + yOffset - 0.45;
            playerPosZ = Mth.lerp(partialTicks, player.zo, player.getZ()) - d * side + d1 * forward;
         }

         Vec3 src = new Vec3(entityPosX, entityPosY, entityPosZ);
         Vec3 dst = new Vec3(playerPosX, playerPosY, playerPosZ);
         double width = 0.020833334F;
         double length = src.distanceTo(dst);
         int segments = 24;
         double cableX = Mth.lerp(partialTicks, cable.xo, cable.getX());
         double cableY = Mth.lerp(partialTicks, cable.yo, cable.getY());
         double cableZ = Mth.lerp(partialTicks, cable.zo, cable.getZ());

         poseStack.pushPose();
         poseStack.translate(entityPosX - cableX, entityPosY - cableY, entityPosZ - cableZ);
         faceVec(poseStack, src, dst);
         Vec3 vecColor1 = SHRenderHelper.getColorFromHex(cable.primaryColor);
         Vec3 vecColor2 = SHRenderHelper.getColorFromHex(cable.secondaryColor);
         RenderSystem.disableCull();

         for (int i = 0; i < segments; i++) {
            double segmentLength = length / segments;
            double start = i * segmentLength;
            double end = i * segmentLength + segmentLength;
            Vec3 color = i % 2 == 0 ? vecColor1 : vecColor2;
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

   private static void v(BufferBuilder buffer, PoseStack poseStack, Vec3 color, double x, double y, double z) {
      buffer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z).setColor((float)color.x, (float)color.y, (float)color.z, 1.0F);
   }

   // fiel: SHRenderHelper.faceVec(src, dst) original (yaw/pitch por atan2)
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

   @Override
   public ResourceLocation getTextureLocation(EntityGrappleRope entity) {
      return ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/arrow.png");
   }
}
