package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.entity.effect.EntityEarthCrack;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.Random;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderEarthCrack extends Render {
   public RenderEarthCrack() {
   }

   public void doRender(EntityEarthCrack entity, double x, double y, double z, float entityYaw, float partialTicks) {
      LivingEntity target = entity.target;
      if (target != null) {
         int hex = HeroRenderProp.getHex(HeroTracker.iter(entity.caster), entity.caster, RenderPropSpellcasting.class, t -> t.colorEarthCrack, 11757311);
         Random rand = new Random();
         Random randPrev = new Random();
         double entityX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
         double entityY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
         double entityZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
         double targetX = target.lastTickPosX + (target.posX - target.lastTickPosX) * partialTicks;
         double targetY = target.lastTickPosY + (target.posY - target.lastTickPosY) * partialTicks;
         double targetZ = target.lastTickPosZ + (target.posZ - target.lastTickPosZ) * partialTicks;
         long seed = -2743867098925L + 1047228 * entity.getEntityId();
         int ao = Minecraft.getMinecraft().gameSettings.ambientOcclusion;
         int layers = 3 + ao * 4;
         int segments = 6;
         Vec3 src = Vectors.centerOf(entity);
         Vec3 dst = Vec3.createVectorHelper(targetX, targetY, targetZ);
         double d = src.distanceTo(dst);
         float intensity = (float)(1.5 / d) * FiskMath.curveCrests(Math.min((entity.ticksExisted + partialTicks) / 60.0F * 2.5F, 1.0F));
         float alpha = FiskMath.animate(entity.ticksExisted + partialTicks, 60.0F, 0.0F, 10.0F, 3.0F) / 2.0F;
         float[] color = SHRenderHelper.hexToRGB(hex);
         GL11.glPushMatrix();
         GL11.glTranslated(x - entityX, y - entityY, z - entityZ);
         GL11.glScalef(-1.0F, -1.0F, -1.0F);
         SHRenderHelper.setupRenderLightning();

         for (int i = 0; i < 3; i++) {
            dst = dst.addVector(0.0, target.height / 4.0F, 0.0);
            segments = 1 + Math.min(Mth.ceiling_double_int(d / 3.0), 8);
            this.renderLightning(rand, randPrev, entity.ticksExisted + i * 1000, layers, src, dst, segments, intensity, color, alpha, seed);
         }

         Tessellator tessellator = Tessellator.instance;
         d = src.distanceTo(dst) + target.height;
         GL11.glDepthMask(false);
         GL11.glTranslated(-src.xCoord, -src.yCoord, -src.zCoord);
         SHRenderHelper.faceVec(dst, src);

         for (int layer = 0; layer < layers; layer++) {
            double size = (target.width * 2.0F + (layer < layers ? layer * (16.0 / layers) : 0.0)) / 16.0;
            float opacity = alpha / layers;
            float f = 0.0F;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(color[0], color[1], color[2], f);
            tessellator.addVertex(size, size, d);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], opacity);
            tessellator.addVertex(size, size, 0.0);
            tessellator.addVertex(-size, size, 0.0);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], f);
            tessellator.addVertex(-size, size, d);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], opacity);
            tessellator.addVertex(-size, -size, 0.0);
            tessellator.addVertex(size, -size, 0.0);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], f);
            tessellator.addVertex(size, -size, d);
            tessellator.addVertex(-size, -size, d);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], opacity);
            tessellator.addVertex(-size, size, 0.0);
            tessellator.addVertex(-size, -size, 0.0);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], f);
            tessellator.addVertex(-size, -size, d);
            tessellator.addVertex(-size, size, d);
            tessellator.addVertex(size, -size, d);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], opacity);
            tessellator.addVertex(size, -size, 0.0);
            tessellator.addVertex(size, size, 0.0);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], f);
            tessellator.addVertex(size, size, d);
            tessellator.addVertex(size, -size, d);
            tessellator.addVertex(size, size, d);
            tessellator.addVertex(-size, size, d);
            tessellator.addVertex(-size, -size, d);
            tessellator.setColorRGBA_F(color[0], color[1], color[2], opacity);
            tessellator.addVertex(-size, size, 0.0);
            tessellator.addVertex(size, size, 0.0);
            tessellator.addVertex(size, -size, 0.0);
            tessellator.addVertex(-size, -size, 0.0);
            tessellator.draw();
         }

         SHRenderHelper.finishRenderLightning();
         GL11.glPopMatrix();
      }
   }

   private void renderLightning(
      Random rand, Random randPrev, int ticks, int layers, Vec3 src, Vec3 dst, int segments, float intensity, float[] color, float alpha, long seed
   ) {
      Tessellator tessellator = Tessellator.instance;

      for (int layer = 0; layer <= layers; layer++) {
         double size = (0.25 + (layer < layers ? layer * (4.0 / layers) : 0.0)) / 16.0;
         float[] afloat;
         float opacity;
         if (layer < layers) {
            GL11.glDepthMask(false);
            afloat = color;
            opacity = alpha * 0.5F / layers;
         } else {
            GL11.glDepthMask(true);
            afloat = new float[]{1.0F, 1.0F, 1.0F};
            opacity = alpha;
         }

         rand.setSeed(seed + ticks / 2 * 10);
         randPrev.setSeed(seed + (ticks - 1) / 2 * 10);
         Vec3 src1 = src;
         Vec3 dst1 = dst;
         GL11.glPushMatrix();
         GL11.glTranslated(-src1.xCoord, -src1.yCoord, -src1.zCoord);
         SHRenderHelper.faceVec(dst1, src1);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         double length = src1.distanceTo(dst1);
         src1 = Vec3.createVectorHelper(0.0, 0.0, 0.0);

         for (int i = 0; i < segments; i++) {
            float f = (float)i / segments;
            dst1 = Vec3.createVectorHelper(0.0, (i + 1) * length / segments, 0.0);
            if (i < segments - 1) {
               float angle = (float)Math.toRadians(90.0F * intensity) * (1.0F - f);
               dst1.rotateAroundX((SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
               dst1.rotateAroundY((SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
               dst1.rotateAroundZ((SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
            } else {
               dst1 = Vec3.createVectorHelper(0.0, length, 0.0);
            }

            dst1.yCoord = Mth.clamp_double(dst1.yCoord, 0.0, length);
            double segmentLength = src1.distanceTo(dst1);
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], opacity);
            tessellator.addVertex(size, size, segmentLength);
            tessellator.addVertex(size, size, 0.0);
            tessellator.addVertex(-size, size, 0.0);
            tessellator.addVertex(-size, size, segmentLength);
            tessellator.addVertex(-size, -size, 0.0);
            tessellator.addVertex(size, -size, 0.0);
            tessellator.addVertex(size, -size, segmentLength);
            tessellator.addVertex(-size, -size, segmentLength);
            tessellator.addVertex(-size, size, 0.0);
            tessellator.addVertex(-size, -size, 0.0);
            tessellator.addVertex(-size, -size, segmentLength);
            tessellator.addVertex(-size, size, segmentLength);
            tessellator.addVertex(size, -size, segmentLength);
            tessellator.addVertex(size, -size, 0.0);
            tessellator.addVertex(size, size, 0.0);
            tessellator.addVertex(size, size, segmentLength);
            tessellator.addVertex(size, -size, segmentLength);
            tessellator.addVertex(size, size, segmentLength);
            tessellator.addVertex(-size, size, segmentLength);
            tessellator.addVertex(-size, -size, segmentLength);
            tessellator.addVertex(-size, size, 0.0);
            tessellator.addVertex(size, size, 0.0);
            tessellator.addVertex(size, -size, 0.0);
            tessellator.addVertex(-size, -size, 0.0);
            GL11.glPushMatrix();
            GL11.glTranslated(src1.xCoord, src1.yCoord, src1.zCoord);
            SHRenderHelper.faceVec(src1, dst1);
            tessellator.draw();
            GL11.glPopMatrix();
            src1 = dst1;
         }

         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntityEarthCrack)entity, x, y, z, entityYaw, partialTicks);
   }
}
