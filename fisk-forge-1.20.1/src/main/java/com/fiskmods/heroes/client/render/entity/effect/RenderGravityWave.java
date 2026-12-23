package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropGravityManip;
import com.fiskmods.heroes.common.entity.effect.EntityGravityWave;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderGravityWave extends Render {
   private static final Vec3 DEFAULT_COLOR = SHRenderHelper.getColorFromHex(3334399);

   public RenderGravityWave() {
   }

   public void doRender(EntityGravityWave entity, double x, double y, double z, float entityYaw, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      if (entity.sideHit == 2 || entity.sideHit == 3) {
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      } else if (entity.sideHit > 3) {
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      }

      Vec3 color = entity.casterEntity != null
         ? AbstractRenderPropColor.get(HeroTracker.iter(entity.casterEntity), entity, RenderPropGravityManip.class, DEFAULT_COLOR)
         : DEFAULT_COLOR;
      float progress = Math.min((entity.ticksExisted + partialTicks) / 16.0F, 1.0F);
      float alpha = (1.0F - progress) / 2.0F;
      float r1 = entity.radius / 2.0F * progress;
      float r0 = r1 / 1.5F;
      float angleIncr = 10.0F;
      Vec3 prevV1 = Vec3.createVectorHelper(0.0, 0.0, r1);
      Vec3 prevV0 = Vec3.createVectorHelper(0.0, 0.0, r0);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();

      for (int i = 0; i <= 360.0F / angleIncr; i++) {
         float f = i * angleIncr;
         Vec3 v1 = Vec3.createVectorHelper(0.0, 0.0, r1);
         Vec3 v0 = Vec3.createVectorHelper(0.0, 0.0, r0);
         v1.rotateAroundY(-f * (float) Math.PI / 180.0F);
         v0.rotateAroundY(-f * (float) Math.PI / 180.0F);
         tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, alpha);
         tessellator.addVertex(prevV1.xCoord, 0.0, prevV1.zCoord);
         tessellator.addVertex(v1.xCoord, 0.0, v1.zCoord);
         tessellator.setColorRGBA_F((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, 0.0F);
         tessellator.addVertex(v0.xCoord, 0.0, v0.zCoord);
         tessellator.addVertex(prevV0.xCoord, 0.0, prevV0.zCoord);
         prevV1 = Vectors.copy(v1);
         prevV0 = Vectors.copy(v0);
      }

      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      SHRenderHelper.setupRenderLightning();
      tessellator.draw();
      SHRenderHelper.finishRenderLightning();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntityGravityWave)entity, x, y, z, entityYaw, partialTicks);
   }
}
