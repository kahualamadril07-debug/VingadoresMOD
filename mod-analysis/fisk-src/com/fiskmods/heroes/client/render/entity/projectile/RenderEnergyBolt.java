package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.common.entity.projectile.EntityEnergyBolt;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderEnergyBolt extends Render {
   public RenderEnergyBolt() {
   }

   public void renderBolt(EntityEnergyBolt entity, double x, double y, double z, float f, float partialTicks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      Vec3 src = Vec3.func_72443_a(entity.field_70142_S, entity.field_70137_T, entity.field_70136_U);
      Vec3 dst = Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
      Vec3 color = entity.getColor();
      int ao = Minecraft.func_71410_x().field_71474_y.field_74348_k;
      int layers = 10 + ao * 20;
      src = dst.func_72444_a(src);
      dst = dst.func_72444_a(dst);
      src = src.func_72432_b();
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
            GL11.glColor4d(color.field_72450_a, color.field_72448_b, color.field_72449_c, 1.0F / layers / 2.0F);
            GL11.glDepthMask(false);
         } else {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDepthMask(true);
         }

         double size = 0.325 + (i < layers ? i * (2.5 / layers) : 0.0);
         double d = (i < layers ? 1.0 - i * (1.0 / layers) : 0.0) * 0.1;
         double width = 0.0625 * size;
         double height = 0.0625 * size;
         double length = src.func_72438_d(dst) + d;
         tessellator.func_78382_b();
         tessellator.func_78377_a(-width, height, length);
         tessellator.func_78377_a(width, height, length);
         tessellator.func_78377_a(width, height, -d);
         tessellator.func_78377_a(-width, height, -d);
         tessellator.func_78377_a(width, -height, -d);
         tessellator.func_78377_a(width, -height, length);
         tessellator.func_78377_a(-width, -height, length);
         tessellator.func_78377_a(-width, -height, -d);
         tessellator.func_78377_a(-width, -height, -d);
         tessellator.func_78377_a(-width, -height, length);
         tessellator.func_78377_a(-width, height, length);
         tessellator.func_78377_a(-width, height, -d);
         tessellator.func_78377_a(width, height, length);
         tessellator.func_78377_a(width, -height, length);
         tessellator.func_78377_a(width, -height, -d);
         tessellator.func_78377_a(width, height, -d);
         tessellator.func_78377_a(width, -height, length);
         tessellator.func_78377_a(width, height, length);
         tessellator.func_78377_a(-width, height, length);
         tessellator.func_78377_a(-width, -height, length);
         tessellator.func_78377_a(width, -height, -d);
         tessellator.func_78377_a(width, height, -d);
         tessellator.func_78377_a(-width, height, -d);
         tessellator.func_78377_a(-width, -height, -d);
         tessellator.func_78381_a();
      }

      SHRenderHelper.resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderBolt((EntityEnergyBolt)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }
}
