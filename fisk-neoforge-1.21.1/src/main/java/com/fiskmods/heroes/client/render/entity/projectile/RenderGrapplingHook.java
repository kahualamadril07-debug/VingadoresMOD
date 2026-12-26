package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelGrapplingHook;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityGrapplingHook;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderGrapplingHook (1.7.10): cabo cinza segmentado + gancho.
 * NOTA (1.21.1): cabo como o RenderGrappleRope da F4j (relativo à entidade);
 * o shake field_70249_b do original não tem campo público equivalente.
 */
public class RenderGrapplingHook extends EntityRenderer<AbstractEntityGrapplingHook> {
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/grappling_hook.png");
   public static final ModelGrapplingHook MODEL = new ModelGrapplingHook(ModelGrapplingHook.createBodyLayer().bakeRoot());

   public RenderGrapplingHook(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(AbstractEntityGrapplingHook entity) {
      return TEXTURE;
   }

   @Override
   public void render(AbstractEntityGrapplingHook entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (entity.getOwner() instanceof Player shooter) {
         Entity target = entity.getAttachment();
         if (target != null) {
            this.renderCable(entity, shooter, target, poseStack, partialTicks);
         }
      }

      poseStack.pushPose();
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F)));
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()))));
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI / 2.0F));
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.PI));
      poseStack.translate(0.0F, -0.3125F, 0.0F);
      MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1, SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer));
      poseStack.popPose();

      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
   }

   private void renderCable(AbstractEntityGrapplingHook entity, Player shooter, Entity target, PoseStack poseStack, float partialTicks) {
      Minecraft mc = Minecraft.getInstance();
      Vec3 vec3;
      if (target == shooter) {
         float f9 = shooter.getAttackAnim(partialTicks);
         float f10 = Mth.sin(Mth.cos(f9) * (float)Math.PI);
         vec3 = new Vec3(-0.375, -0.15, 0.5);
         vec3 = rotateAroundX(vec3, -SHRenderHelper.interpolate(target.getXRot(), target.xRotO) * (float)Math.PI / 180.0F);
         vec3 = rotateAroundY(vec3, -SHRenderHelper.interpolate(target.getYRot(), target.yRotO) * (float)Math.PI / 180.0F);
         vec3 = rotateAroundY(vec3, f10 * 0.5F);
      } else {
         vec3 = Vec3.ZERO;
      }

      double entityPosX = Mth.lerp(partialTicks, entity.xo, entity.getX());
      double entityPosY = Mth.lerp(partialTicks, entity.yo, entity.getY());
      double entityPosZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
      double targetPosX = Mth.lerp(partialTicks, target.xo, target.getX()) + vec3.x;
      double targetPosY = Mth.lerp(partialTicks, target.yo, target.getY()) + vec3.y;
      double targetPosZ = Mth.lerp(partialTicks, target.zo, target.getZ()) + vec3.z;
      if (target == shooter) {
         if (!mc.options.getCameraType().isFirstPerson() || target != mc.player) {
            float renderYawOffset = SHRenderHelper.interpolate(shooter.yBodyRot, shooter.yBodyRotO) * (float)Math.PI / 180.0F;
            double side = 0.4;
            double forward = 0.3;
            double yOffset = (target == mc.player ? 0.0 : target.getEyeHeight()) - 0.3;
            double d = Mth.sin(renderYawOffset);
            double d1 = Mth.cos(renderYawOffset);
            targetPosX = Mth.lerp(partialTicks, target.xo, target.getX()) - d1 * side - d * forward;
            targetPosY = Mth.lerp(partialTicks, target.yo, target.getY()) + yOffset - 0.45;
            targetPosZ = Mth.lerp(partialTicks, target.zo, target.getZ()) - d * side + d1 * forward;
         }
      } else {
         targetPosY = Mth.lerp(partialTicks, target.yo, target.getY()) + target.getBbHeight() / 2.0F;
         if (target instanceof Player player) {
            targetPosY += Vectors.getOffset(player) - Vars.SCALE.get(player) * 1.62F;
         }
      }

      Vec3 dst = new Vec3(targetPosX - entityPosX, targetPosY - entityPosY, targetPosZ - entityPosZ);
      double width = 0.015625;
      double length = dst.length();
      int segments = 24;
      poseStack.pushPose();
      faceVec(poseStack, Vec3.ZERO, dst);
      RenderSystem.disableCull();

      for (int i = 0; i < segments; i++) {
         double segmentLength = length / segments;
         double start = i * segmentLength;
         double end = i * segmentLength + segmentLength;
         float gray = i % 2 == 0 ? 0.2F : 0.25F;
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         v(buffer, poseStack, gray, width, width, end);
         v(buffer, poseStack, gray, width, width, start);
         v(buffer, poseStack, gray, -width, width, start);
         v(buffer, poseStack, gray, -width, width, end);
         v(buffer, poseStack, gray, -width, -width, start);
         v(buffer, poseStack, gray, width, -width, start);
         v(buffer, poseStack, gray, width, -width, end);
         v(buffer, poseStack, gray, -width, -width, end);
         v(buffer, poseStack, gray, -width, width, start);
         v(buffer, poseStack, gray, -width, -width, start);
         v(buffer, poseStack, gray, -width, -width, end);
         v(buffer, poseStack, gray, -width, width, end);
         v(buffer, poseStack, gray, width, -width, start);
         v(buffer, poseStack, gray, width, width, start);
         v(buffer, poseStack, gray, width, width, end);
         v(buffer, poseStack, gray, width, -width, end);
         if (i == segments - 1) {
            v(buffer, poseStack, gray, width, -width, end);
            v(buffer, poseStack, gray, width, width, end);
            v(buffer, poseStack, gray, -width, width, end);
            v(buffer, poseStack, gray, -width, -width, end);
         } else if (i == 0) {
            v(buffer, poseStack, gray, -width, width, start);
            v(buffer, poseStack, gray, width, width, start);
            v(buffer, poseStack, gray, width, -width, start);
            v(buffer, poseStack, gray, -width, -width, start);
         }

         BufferUploader.drawWithShader(buffer.build());
      }

      RenderSystem.enableCull();
      poseStack.popPose();
   }

   private static void v(BufferBuilder buffer, PoseStack poseStack, float gray, double x, double y, double z) {
      buffer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z).setColor(gray, gray, gray, 1.0F);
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
