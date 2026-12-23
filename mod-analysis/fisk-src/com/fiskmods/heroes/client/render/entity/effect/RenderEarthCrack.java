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
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderEarthCrack extends Render {
   public RenderEarthCrack() {
   }

   public void doRender(EntityEarthCrack entity, double x, double y, double z, float entityYaw, float partialTicks) {
      EntityLivingBase target = entity.target;
      if (target != null) {
         int hex = HeroRenderProp.getHex(HeroTracker.iter(entity.caster), entity.caster, RenderPropSpellcasting.class, t -> t.colorEarthCrack, 11757311);
         Random rand = new Random();
         Random randPrev = new Random();
         double entityX = entity.field_70142_S + (entity.field_70165_t - entity.field_70142_S) * partialTicks;
         double entityY = entity.field_70137_T + (entity.field_70163_u - entity.field_70137_T) * partialTicks;
         double entityZ = entity.field_70136_U + (entity.field_70161_v - entity.field_70136_U) * partialTicks;
         double targetX = target.field_70142_S + (target.field_70165_t - target.field_70142_S) * partialTicks;
         double targetY = target.field_70137_T + (target.field_70163_u - target.field_70137_T) * partialTicks;
         double targetZ = target.field_70136_U + (target.field_70161_v - target.field_70136_U) * partialTicks;
         long seed = -2743867098925L + 1047228 * entity.func_145782_y();
         int ao = Minecraft.func_71410_x().field_71474_y.field_74348_k;
         int layers = 3 + ao * 4;
         int segments = 6;
         Vec3 src = Vectors.centerOf(entity);
         Vec3 dst = Vec3.func_72443_a(targetX, targetY, targetZ);
         double d = src.func_72438_d(dst);
         float intensity = (float)(1.5 / d) * FiskMath.curveCrests(Math.min((entity.field_70173_aa + partialTicks) / 60.0F * 2.5F, 1.0F));
         float alpha = FiskMath.animate(entity.field_70173_aa + partialTicks, 60.0F, 0.0F, 10.0F, 3.0F) / 2.0F;
         float[] color = SHRenderHelper.hexToRGB(hex);
         GL11.glPushMatrix();
         GL11.glTranslated(x - entityX, y - entityY, z - entityZ);
         GL11.glScalef(-1.0F, -1.0F, -1.0F);
         SHRenderHelper.setupRenderLightning();

         for (int i = 0; i < 3; i++) {
            dst = dst.func_72441_c(0.0, target.field_70131_O / 4.0F, 0.0);
            segments = 1 + Math.min(MathHelper.func_76143_f(d / 3.0), 8);
            this.renderLightning(rand, randPrev, entity.field_70173_aa + i * 1000, layers, src, dst, segments, intensity, color, alpha, seed);
         }

         Tessellator tessellator = Tessellator.field_78398_a;
         d = src.func_72438_d(dst) + target.field_70131_O;
         GL11.glDepthMask(false);
         GL11.glTranslated(-src.field_72450_a, -src.field_72448_b, -src.field_72449_c);
         SHRenderHelper.faceVec(dst, src);

         for (int layer = 0; layer < layers; layer++) {
            double size = (target.field_70130_N * 2.0F + (layer < layers ? layer * (16.0 / layers) : 0.0)) / 16.0;
            float opacity = alpha / layers;
            float f = 0.0F;
            tessellator.func_78382_b();
            tessellator.func_78369_a(color[0], color[1], color[2], f);
            tessellator.func_78377_a(size, size, d);
            tessellator.func_78369_a(color[0], color[1], color[2], opacity);
            tessellator.func_78377_a(size, size, 0.0);
            tessellator.func_78377_a(-size, size, 0.0);
            tessellator.func_78369_a(color[0], color[1], color[2], f);
            tessellator.func_78377_a(-size, size, d);
            tessellator.func_78369_a(color[0], color[1], color[2], opacity);
            tessellator.func_78377_a(-size, -size, 0.0);
            tessellator.func_78377_a(size, -size, 0.0);
            tessellator.func_78369_a(color[0], color[1], color[2], f);
            tessellator.func_78377_a(size, -size, d);
            tessellator.func_78377_a(-size, -size, d);
            tessellator.func_78369_a(color[0], color[1], color[2], opacity);
            tessellator.func_78377_a(-size, size, 0.0);
            tessellator.func_78377_a(-size, -size, 0.0);
            tessellator.func_78369_a(color[0], color[1], color[2], f);
            tessellator.func_78377_a(-size, -size, d);
            tessellator.func_78377_a(-size, size, d);
            tessellator.func_78377_a(size, -size, d);
            tessellator.func_78369_a(color[0], color[1], color[2], opacity);
            tessellator.func_78377_a(size, -size, 0.0);
            tessellator.func_78377_a(size, size, 0.0);
            tessellator.func_78369_a(color[0], color[1], color[2], f);
            tessellator.func_78377_a(size, size, d);
            tessellator.func_78377_a(size, -size, d);
            tessellator.func_78377_a(size, size, d);
            tessellator.func_78377_a(-size, size, d);
            tessellator.func_78377_a(-size, -size, d);
            tessellator.func_78369_a(color[0], color[1], color[2], opacity);
            tessellator.func_78377_a(-size, size, 0.0);
            tessellator.func_78377_a(size, size, 0.0);
            tessellator.func_78377_a(size, -size, 0.0);
            tessellator.func_78377_a(-size, -size, 0.0);
            tessellator.func_78381_a();
         }

         SHRenderHelper.finishRenderLightning();
         GL11.glPopMatrix();
      }
   }

   private void renderLightning(
      Random rand, Random randPrev, int ticks, int layers, Vec3 src, Vec3 dst, int segments, float intensity, float[] color, float alpha, long seed
   ) {
      Tessellator tessellator = Tessellator.field_78398_a;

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
         GL11.glTranslated(-src1.field_72450_a, -src1.field_72448_b, -src1.field_72449_c);
         SHRenderHelper.faceVec(dst1, src1);
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         double length = src1.func_72438_d(dst1);
         src1 = Vec3.func_72443_a(0.0, 0.0, 0.0);

         for (int i = 0; i < segments; i++) {
            float f = (float)i / segments;
            dst1 = Vec3.func_72443_a(0.0, (i + 1) * length / segments, 0.0);
            if (i < segments - 1) {
               float angle = (float)Math.toRadians(90.0F * intensity) * (1.0F - f);
               dst1.func_72440_a((SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
               dst1.func_72442_b((SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
               dst1.func_72446_c((SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
            } else {
               dst1 = Vec3.func_72443_a(0.0, length, 0.0);
            }

            dst1.field_72448_b = MathHelper.func_151237_a(dst1.field_72448_b, 0.0, length);
            double segmentLength = src1.func_72438_d(dst1);
            tessellator.func_78382_b();
            tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], opacity);
            tessellator.func_78377_a(size, size, segmentLength);
            tessellator.func_78377_a(size, size, 0.0);
            tessellator.func_78377_a(-size, size, 0.0);
            tessellator.func_78377_a(-size, size, segmentLength);
            tessellator.func_78377_a(-size, -size, 0.0);
            tessellator.func_78377_a(size, -size, 0.0);
            tessellator.func_78377_a(size, -size, segmentLength);
            tessellator.func_78377_a(-size, -size, segmentLength);
            tessellator.func_78377_a(-size, size, 0.0);
            tessellator.func_78377_a(-size, -size, 0.0);
            tessellator.func_78377_a(-size, -size, segmentLength);
            tessellator.func_78377_a(-size, size, segmentLength);
            tessellator.func_78377_a(size, -size, segmentLength);
            tessellator.func_78377_a(size, -size, 0.0);
            tessellator.func_78377_a(size, size, 0.0);
            tessellator.func_78377_a(size, size, segmentLength);
            tessellator.func_78377_a(size, -size, segmentLength);
            tessellator.func_78377_a(size, size, segmentLength);
            tessellator.func_78377_a(-size, size, segmentLength);
            tessellator.func_78377_a(-size, -size, segmentLength);
            tessellator.func_78377_a(-size, size, 0.0);
            tessellator.func_78377_a(size, size, 0.0);
            tessellator.func_78377_a(size, -size, 0.0);
            tessellator.func_78377_a(-size, -size, 0.0);
            GL11.glPushMatrix();
            GL11.glTranslated(src1.field_72450_a, src1.field_72448_b, src1.field_72449_c);
            SHRenderHelper.faceVec(src1, dst1);
            tessellator.func_78381_a();
            GL11.glPopMatrix();
            src1 = dst1;
         }

         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntityEarthCrack)entity, x, y, z, entityYaw, partialTicks);
   }
}
