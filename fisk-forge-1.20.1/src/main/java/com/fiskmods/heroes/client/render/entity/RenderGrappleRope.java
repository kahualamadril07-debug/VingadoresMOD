package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.RenderManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderGrappleRope extends Render {
   public RenderGrappleRope() {
      this.shadowSize = 0.0F;
   }

   public void renderCable(EntityGrappleRope cable, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      Player player = cable.player;
      LivingEntity entity = cable.entity;
      if (cable.isAlive()) {
         float f9 = player.getSwingProgress(partialTicks);
         float f10 = Mth.sin(Mth.sqrt(f9) * (float) Math.PI);
         Vec3 vec3 = Vec3.createVectorHelper(-0.35, -0.1, 0.35);
         vec3.xRot(-SHRenderHelper.interpolate(player.xRot, player.xRotO) * (float) Math.PI / 180.0F);
         vec3.yRot(-SHRenderHelper.interpolate(player.yRot, player.yRotO) * (float) Math.PI / 180.0F);
         vec3.yRot(f10 * 0.5F);
         double entityPosX = SHRenderHelper.interpolate(entity.posX, entity.xo);
         double entityPosY = SHRenderHelper.interpolate(entity.posY, entity.yo)
            + entity.height / 2.0F
            - (entity == Minecraft.getMinecraft().thePlayer ? 1.62F : 0.0F);
         double entityPosZ = SHRenderHelper.interpolate(entity.posZ, entity.zo);
         double playerPosX = SHRenderHelper.interpolate(player.posX, player.xo) + vec3.x;
         double playerPosY = SHRenderHelper.interpolate(player.posY, player.yo) + vec3.y;
         double playerPosZ = SHRenderHelper.interpolate(player.posZ, player.zo) + vec3.z;
         if (this.renderManager.options.thirdPersonView > 0 || player != Minecraft.getMinecraft().thePlayer) {
            float renderYawOffset = SHRenderHelper.interpolate(player.renderYawOffset, player.prevRenderYawOffset) * (float) Math.PI / 180.0F;
            double side = 0.3;
            double forward = 0.3;
            double yOffset = (player == Minecraft.getMinecraft().thePlayer ? 0.0 : player.getEyeHeight()) - 0.3;
            double d = Mth.sin(renderYawOffset);
            double d1 = Mth.cos(renderYawOffset);
            playerPosX = SHRenderHelper.interpolate(player.posX, player.xo) - d1 * side - d * forward;
            playerPosY = SHRenderHelper.interpolate(player.posY, player.yo) + yOffset - 0.45;
            playerPosZ = SHRenderHelper.interpolate(player.posZ, player.zo) - d * side + d1 * forward;
         }

         Vec3 src = Vec3.createVectorHelper(entityPosX, entityPosY, entityPosZ);
         Vec3 dst = Vec3.createVectorHelper(playerPosX, playerPosY, playerPosZ);
         double width = 0.020833334F;
         double length = src.distanceTo(dst);
         byte segments = 24;
         x = entityPosX - RenderManager.renderPosX;
         y = entityPosY - RenderManager.renderPosY;
         z = entityPosZ - RenderManager.renderPosZ;
         GL11.glTranslated(x, y, z);
         SHRenderHelper.faceVec(src, dst);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         Vec3 vecColor1 = SHRenderHelper.getColorFromHex(cable.primaryColor);
         Vec3 vecColor2 = SHRenderHelper.getColorFromHex(cable.secondaryColor);

         for (int i = 0; i < segments; i++) {
            double segmentLength = length / segments;
            double start = i * segmentLength;
            double end = i * segmentLength + segmentLength;
            tessellator.startDrawingQuads();
            if (i % 2 == 0) {
               tessellator.setColorRGBA_F((float)vecColor1.x, (float)vecColor1.y, (float)vecColor1.z, 1.0F);
            } else {
               tessellator.setColorRGBA_F((float)vecColor2.x, (float)vecColor2.y, (float)vecColor2.z, 1.0F);
            }

            tessellator.addVertex(width, width, end);
            tessellator.addVertex(width, width, start);
            tessellator.addVertex(-width, width, start);
            tessellator.addVertex(-width, width, end);
            tessellator.addVertex(-width, -width, start);
            tessellator.addVertex(width, -width, start);
            tessellator.addVertex(width, -width, end);
            tessellator.addVertex(-width, -width, end);
            tessellator.addVertex(-width, width, start);
            tessellator.addVertex(-width, -width, start);
            tessellator.addVertex(-width, -width, end);
            tessellator.addVertex(-width, width, end);
            tessellator.addVertex(width, -width, end);
            tessellator.addVertex(width, -width, start);
            tessellator.addVertex(width, width, start);
            tessellator.addVertex(width, width, end);
            if (i == segments - 1) {
               tessellator.addVertex(width, -width, end);
               tessellator.addVertex(width, width, end);
               tessellator.addVertex(-width, width, end);
               tessellator.addVertex(-width, -width, end);
            } else if (i == 0) {
               tessellator.addVertex(-width, width, start);
               tessellator.addVertex(width, width, start);
               tessellator.addVertex(width, -width, start);
               tessellator.addVertex(-width, -width, start);
            }

            tessellator.draw();
         }

         GL11.glEnable(3553);
         GL11.glEnable(2896);
      }

      GL11.glPopMatrix();
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderCable((EntityGrappleRope)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return new ResourceLocation("textures/entity/arrow.png");
   }
}
