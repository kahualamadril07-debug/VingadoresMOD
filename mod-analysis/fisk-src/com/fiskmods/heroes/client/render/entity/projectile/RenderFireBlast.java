package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.entity.projectile.EntityFireBlast;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderFireBlast extends Render {
   public RenderFireBlast() {
   }

   public void doRender(EntityFireBlast entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.field_70126_B + (entity.field_70177_z - entity.field_70126_B) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks, 0.0F, 0.0F, 1.0F);
      render(0.25F, entity.field_70173_aa + partialTicks);
      GL11.glPopMatrix();
   }

   public static void render(float scale, float ticks) {
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.003921569F);
      SHRenderHelper.setLighting(15728880);

      for (int i = 0; i < 10; i++) {
         float f = ticks * 2.0F + i * 10000;
         GL11.glPushMatrix();
         GL11.glRotatef(f, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(f, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(f, 0.0F, 0.0F, 1.0F);
         SHRenderHooks.renderFire(scale, 1.0F);
         GL11.glPopMatrix();
      }

      SHRenderHelper.resetLighting();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(2896);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityFireBlast)entity, x, y, z, f, partialTicks);
   }
}
