package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelGrapplingHook;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.AbstractEntityGrapplingHook;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.RenderManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderGrapplingHook extends Render {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/grappling_hook.png");
   public static final ModelGrapplingHook MODEL = new ModelGrapplingHook();

   public RenderGrapplingHook() {
   }

   public void render(AbstractEntityGrapplingHook entity, double x, double y, double z, float f, float partialTicks) {
      if (entity.getShooter() instanceof Player) {
         Player shooter = (Player)entity.getShooter();
         Entity target = entity.getAttachment();
         if (target != null) {
            GL11.glPushMatrix();
            Tessellator tessellator = Tessellator.instance;
            RenderManager renderManager = RenderManager.instance;
            Vec3 vec3;
            if (target == shooter) {
               float f9 = shooter.getSwingProgress(partialTicks);
               float f10 = Mth.sin(Mth.sqrt_float(f9) * (float) Math.PI);
               vec3 = Vec3.createVectorHelper(-0.375, -0.15, 0.5);
               vec3.rotateAroundX(-SHRenderHelper.interpolate(target.rotationPitch, target.prevRotationPitch) * (float) Math.PI / 180.0F);
               vec3.rotateAroundY(-SHRenderHelper.interpolate(target.rotationYaw, target.prevRotationYaw) * (float) Math.PI / 180.0F);
               vec3.rotateAroundY(f10 * 0.5F);
            } else {
               vec3 = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            }

            double entityPosX = SHRenderHelper.interpolate(entity.posX, entity.prevPosX);
            double entityPosY = SHRenderHelper.interpolate(entity.posY, entity.prevPosY);
            double entityPosZ = SHRenderHelper.interpolate(entity.posZ, entity.prevPosZ);
            double targetPosX = SHRenderHelper.interpolate(target.posX, target.prevPosX) + vec3.xCoord;
            double targetPosY = SHRenderHelper.interpolate(target.posY, target.prevPosY) + vec3.yCoord;
            double targetPosZ = SHRenderHelper.interpolate(target.posZ, target.prevPosZ) + vec3.zCoord;
            if (target == shooter) {
               if (renderManager.options.thirdPersonView > 0 || target != Minecraft.getMinecraft().thePlayer) {
                  float renderYawOffset = SHRenderHelper.interpolate(shooter.renderYawOffset, shooter.prevRenderYawOffset) * (float) Math.PI / 180.0F;
                  double side = 0.4;
                  double forward = 0.3;
                  double yOffset = (target == Minecraft.getMinecraft().thePlayer ? 0.0 : target.getEyeHeight()) - 0.3;
                  double d = Mth.sin(renderYawOffset);
                  double d1 = Mth.cos(renderYawOffset);
                  targetPosX = SHRenderHelper.interpolate(target.posX, target.prevPosX) - d1 * side - d * forward;
                  targetPosY = SHRenderHelper.interpolate(target.posY, target.prevPosY) + yOffset - 0.45;
                  targetPosZ = SHRenderHelper.interpolate(target.posZ, target.prevPosZ) - d * side + d1 * forward;
               }
            } else {
               targetPosY = SHRenderHelper.interpolate(target.posY, target.prevPosY) + target.height / 2.0F;
               if (target instanceof Player) {
                  targetPosY += Vectors.getOffset((Player)target) - Vars.SCALE.get(target) * 1.62F;
               }
            }

            Vec3 src = Vec3.createVectorHelper(entityPosX, entityPosY, entityPosZ);
            Vec3 dst = Vec3.createVectorHelper(targetPosX, targetPosY, targetPosZ);
            double width = 0.015625;
            double length = src.distanceTo(dst);
            byte segments = 24;
            x = entityPosX - RenderManager.renderPosX;
            y = entityPosY - RenderManager.renderPosY;
            z = entityPosZ - RenderManager.renderPosZ;
            GL11.glTranslated(x, y, z);
            SHRenderHelper.faceVec(src, dst);
            GL11.glDisable(3553);
            GL11.glDisable(2896);

            for (int i = 0; i < segments; i++) {
               double segmentLength = length / segments;
               double start = i * segmentLength;
               double end = i * segmentLength + segmentLength;
               tessellator.startDrawingQuads();
               if (i % 2 == 0) {
                  tessellator.setColorRGBA_F(0.2F, 0.2F, 0.2F, 1.0F);
               } else {
                  tessellator.setColorRGBA_F(0.25F, 0.25F, 0.25F, 1.0F);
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
            GL11.glPopMatrix();
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      float f11 = entity.arrowShake - partialTicks;
      if (f11 > 0.0F) {
         float f12 = -Mth.sin(f11 * 3.0F) * f11;
         GL11.glRotatef(f12, 0.0F, 0.0F, 1.0F);
      }

      GL11.glDisable(32826);
      this.bindEntityTexture(entity);
      GL11.glTranslatef(0.0F, -0.3125F, 0.0F);
      MODEL.render(SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer));
      GL11.glRotatef(90.0F, 0.0F, 0.0F, -1.0F);
      GL11.glPopMatrix();
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((AbstractEntityGrapplingHook)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return TEXTURE;
   }
}
