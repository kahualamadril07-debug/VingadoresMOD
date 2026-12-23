package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.common.entity.projectile.EntityEnergyBolt;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderEnergyBolt extends Render {
   public RenderEnergyBolt() {
   }

   public void renderBolt(EntityEnergyBolt entity, double x, double y, double z, float f, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      Vec3 src = Vec3.createVectorHelper(entity.lastTickPosX, entity.lastTickPosY, entity.lastTickPosZ);
      Vec3 dst = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
      Vec3 color = entity.getColor();
      int ao = Minecraft.getMinecraft().gameSettings.ambientOcclusion;
      int layers = 10 + ao * 20;
      src = dst.subtract(src);
      dst = dst.subtract(dst);
      src = src.normalize();
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 32772);
      GL11.glAlphaFunc(516, 0.003921569F);
      SHRenderHelper.setLighting(15728880);
      GL11.glTranslatef((float)x, (float)y, (float)z);
      SHRenderHelper.faceVec(src, dst);

      for (int i = 0; i <= layers; i++) {
         if (i < layers) {
            GL11.glColor4d(color.xCoord, color.yCoord, color.zCoord, 1.0F / layers / 2.0F);
            GL11.glDepthMask(false);
         } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDepthMask(true);
         }

         double size = 0.325 + (i < layers ? i * (2.5 / layers) : 0.0);
         double d = (i < layers ? 1.0 - i * (1.0 / layers) : 0.0) * 0.1;
         double width = 0.0625 * size;
         double height = 0.0625 * size;
         double length = src.distanceTo(dst) + d;
         tessellator.startDrawingQuads();
         tessellator.addVertex(-width, height, length);
         tessellator.addVertex(width, height, length);
         tessellator.addVertex(width, height, -d);
         tessellator.addVertex(-width, height, -d);
         tessellator.addVertex(width, -height, -d);
         tessellator.addVertex(width, -height, length);
         tessellator.addVertex(-width, -height, length);
         tessellator.addVertex(-width, -height, -d);
         tessellator.addVertex(-width, -height, -d);
         tessellator.addVertex(-width, -height, length);
         tessellator.addVertex(-width, height, length);
         tessellator.addVertex(-width, height, -d);
         tessellator.addVertex(width, height, length);
         tessellator.addVertex(width, -height, length);
         tessellator.addVertex(width, -height, -d);
         tessellator.addVertex(width, height, -d);
         tessellator.addVertex(width, -height, length);
         tessellator.addVertex(width, height, length);
         tessellator.addVertex(-width, height, length);
         tessellator.addVertex(-width, -height, length);
         tessellator.addVertex(width, -height, -d);
         tessellator.addVertex(width, height, -d);
         tessellator.addVertex(-width, height, -d);
         tessellator.addVertex(-width, -height, -d);
         tessellator.draw();
      }

      SHRenderHelper.resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderBolt((EntityEnergyBolt)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }
}
