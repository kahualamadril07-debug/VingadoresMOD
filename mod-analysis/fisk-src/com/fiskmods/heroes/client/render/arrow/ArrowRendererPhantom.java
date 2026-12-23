package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class ArrowRendererPhantom extends ArrowRenderer {
   public ArrowRendererPhantom() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      float f = 0.1F;
      GL11.glTranslatef(0.0F, -0.625F, 0.0F);
      GL11.glScalef(f, f, f);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);

      for (int i = 0; i < 3; i++) {
         GL11.glTranslatef(1.0F, 0.0F, 0.0F);
         itemRenderer.func_78443_a(mc.field_71439_g, new ItemStack(ModBlocks.unstableQuantumMatter, 1, 2), 0);
      }

      SHRenderHelper.setLighting(15728880);
      if (!inQuiver) {
         Tessellator tessellator = Tessellator.field_78398_a;
         float prevWidth = GL11.glGetFloat(2849);
         float ticks = arrow.field_70173_aa + partialTicks;
         float offset = ticks * 2.0F;
         float angleIncr = 10.0F;
         float range = (5.0F + (1.0F - MathHelper.func_76126_a(ticks / 10.0F))) / 6.0F;
         float color = MathHelper.func_76126_a(ticks / 10.0F);
         if (arrow.field_70175_ag) {
            offset += arrow.func_145782_y() * 100 % 1000;
         }

         GL11.glTranslatef(-1.0F, 0.0F, 0.0F);
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 32772);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glLineWidth(10.0F);

         for (int i = 0; i < 3; i++) {
            tessellator.func_78371_b(3);
            tessellator.func_78370_a(54 + (int)(color * 25.0F), 84, 181, 255);

            for (int j = 0; j <= MathHelper.func_76123_f(360.0F / angleIncr); j++) {
               Vec3 vec3 = Vec3.func_72443_a(0.0, range, 0.0);
               float pitch = j * angleIncr + offset;
               float yaw = i * 120 + offset;
               float roll = i * 120 + offset;
               vec3.func_72440_a(-pitch * (float) Math.PI / 180.0F);
               vec3.func_72442_b(-yaw * (float) Math.PI / 180.0F);
               vec3.func_72446_c(-roll * (float) Math.PI / 180.0F);
               tessellator.func_78377_a(vec3.field_72450_a, vec3.field_72448_b, vec3.field_72449_c);
            }

            tessellator.func_78381_a();
         }

         GL11.glLineWidth(prevWidth);
         GL11.glBlendFunc(770, 771);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glEnable(3553);
      }

      SHRenderHelper.resetLighting();
   }
}
