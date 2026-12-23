package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropGravityManip;
import com.fiskmods.heroes.common.entity.effect.EntityGravityWave;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderGravityWave extends Render {
   private static final Vec3 DEFAULT_COLOR = SHRenderHelper.getColorFromHex(3334399);

   public RenderGravityWave() {
   }

   public void doRender(EntityGravityWave entity, double x, double y, double z, float entityYaw, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.field_70131_O / 2.0F, (float)z);
      if (entity.sideHit == 2 || entity.sideHit == 3) {
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      } else if (entity.sideHit > 3) {
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      }

      Vec3 color = entity.casterEntity != null
         ? AbstractRenderPropColor.get(HeroTracker.iter(entity.casterEntity), entity, RenderPropGravityManip.class, DEFAULT_COLOR)
         : DEFAULT_COLOR;
      float progress = Math.min((entity.field_70173_aa + partialTicks) / 16.0F, 1.0F);
      float alpha = (1.0F - progress) / 2.0F;
      float r1 = entity.radius / 2.0F * progress;
      float r0 = r1 / 1.5F;
      float angleIncr = 10.0F;
      Vec3 prevV1 = Vec3.func_72443_a(0.0, 0.0, r1);
      Vec3 prevV0 = Vec3.func_72443_a(0.0, 0.0, r0);
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();

      for (int i = 0; i <= 360.0F / angleIncr; i++) {
         float f = i * angleIncr;
         Vec3 v1 = Vec3.func_72443_a(0.0, 0.0, r1);
         Vec3 v0 = Vec3.func_72443_a(0.0, 0.0, r0);
         v1.func_72442_b(-f * (float) Math.PI / 180.0F);
         v0.func_72442_b(-f * (float) Math.PI / 180.0F);
         tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, alpha);
         tessellator.func_78377_a(prevV1.field_72450_a, 0.0, prevV1.field_72449_c);
         tessellator.func_78377_a(v1.field_72450_a, 0.0, v1.field_72449_c);
         tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, 0.0F);
         tessellator.func_78377_a(v0.field_72450_a, 0.0, v0.field_72449_c);
         tessellator.func_78377_a(prevV0.field_72450_a, 0.0, prevV0.field_72449_c);
         prevV1 = Vectors.copy(v1);
         prevV0 = Vectors.copy(v0);
      }

      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      SHRenderHelper.setupRenderLightning();
      tessellator.func_78381_a();
      SHRenderHelper.finishRenderLightning();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntityGravityWave)entity, x, y, z, entityYaw, partialTicks);
   }
}
