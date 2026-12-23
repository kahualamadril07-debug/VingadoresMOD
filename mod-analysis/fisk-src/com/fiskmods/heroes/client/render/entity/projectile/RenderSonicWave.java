package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.common.entity.projectile.EntitySonicWave;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderSonicWave extends Render {
   public RenderSonicWave() {
   }

   public void render(EntitySonicWave entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.field_70131_O / 2.0F, (float)z);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.field_70177_z, entity.field_70126_B), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-SHRenderHelper.interpolate(entity.field_70125_A, entity.field_70127_C), 1.0F, 0.0F, 0.0F);
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78369_a(1.0F, 1.0F, 1.0F, entity.getOpacity(partialTicks));
      float angleIncr = 10.0F;
      float radius = entity.getRadius(partialTicks);
      float radius1 = radius / 1.25F;
      float length = Math.max(radius / 5.0F, 0.1F);
      Vec3 prevVec = Vec3.func_72443_a(0.0, radius, 0.0);
      Vec3 prevVec1 = Vec3.func_72443_a(0.0, radius1, 0.0);

      for (int i = 0; i <= 360.0F / angleIncr; i++) {
         Vec3 vec3 = Vec3.func_72443_a(0.0, radius, 0.0);
         Vec3 vec31 = Vec3.func_72443_a(0.0, radius1, 0.0);
         float pitch = 0.0F;
         float yaw = 0.0F;
         float roll = i * angleIncr;
         vec3.func_72440_a(-pitch * (float) Math.PI / 180.0F);
         vec3.func_72442_b(-yaw * (float) Math.PI / 180.0F);
         vec3.func_72446_c(-roll * (float) Math.PI / 180.0F);
         vec31.func_72440_a(-pitch * (float) Math.PI / 180.0F);
         vec31.func_72442_b(-yaw * (float) Math.PI / 180.0F);
         vec31.func_72446_c(-roll * (float) Math.PI / 180.0F);
         tessellator.func_78377_a(vec3.field_72450_a, vec3.field_72448_b, 0.0);
         tessellator.func_78377_a(vec3.field_72450_a, vec3.field_72448_b, length);
         tessellator.func_78377_a(prevVec.field_72450_a, prevVec.field_72448_b, length);
         tessellator.func_78377_a(prevVec.field_72450_a, prevVec.field_72448_b, 0.0);
         tessellator.func_78377_a(vec31.field_72450_a, vec31.field_72448_b, 0.0);
         tessellator.func_78377_a(vec3.field_72450_a, vec3.field_72448_b, 0.0);
         tessellator.func_78377_a(prevVec.field_72450_a, prevVec.field_72448_b, 0.0);
         tessellator.func_78377_a(prevVec1.field_72450_a, prevVec1.field_72448_b, 0.0);
         prevVec = Vectors.copy(vec3);
         prevVec1 = Vectors.copy(vec31);
      }

      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glDepthMask(false);
      tessellator.func_78381_a();
      GL11.glDepthMask(true);
      GL11.glDisable(3042);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(3553);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntitySonicWave)entity, x, y, z, f, partialTicks);
   }
}
