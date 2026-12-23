package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.entity.projectile.EntityColdBall;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderColdBall extends Render {
   public RenderColdBall() {
   }

   public void doRender(EntityColdBall entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.field_70126_B + (entity.field_70177_z - entity.field_70126_B) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.field_70127_C + (entity.field_70125_A - entity.field_70127_C) * partialTicks, 0.0F, 0.0F, 1.0F);
      render(0.25F, entity.field_70173_aa + partialTicks);
      GL11.glPopMatrix();
   }

   public static void render(float scale, float ticks) {
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glBlendFunc(770, 32772);
      SHRenderHelper.setLighting(15728880);
      Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);
      GL11.glColor4f(0.25F, 0.5F, 1.0F, 0.75F);

      for (int i = 0; i < 10; i++) {
         float f = ticks * 2.0F + i * 10000;
         GL11.glPushMatrix();
         GL11.glRotatef(f, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(f, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(f, 0.0F, 0.0F, 1.0F);
         SHRenderHooks.renderFire(Blocks.field_150403_cj.func_149691_a(0, 0), Blocks.field_150432_aD.func_149691_a(0, 0), scale, 1.0F);
         GL11.glPopMatrix();
      }

      SHRenderHelper.resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityColdBall)entity, x, y, z, f, partialTicks);
   }
}
