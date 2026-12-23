package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelSmokePellet;
import com.fiskmods.heroes.common.entity.projectile.EntitySmokePellet;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderSmokePellet extends Render {
   private ModelSmokePellet model = new ModelSmokePellet();

   public RenderSmokePellet() {
   }

   public void render(EntitySmokePellet entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.field_70131_O / 2.0F, (float)z);
      float f1 = entity.field_70173_aa + partialTicks;
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.field_70177_z, entity.field_70126_B), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.field_70125_A, entity.field_70127_C) - f1 * 20.0F, 0.0F, 0.0F, 1.0F);
      float scale = 0.3F;
      GL11.glScalef(scale, -scale, -scale);
      this.func_110777_b(entity);
      this.model.render();
      GL11.glPopMatrix();
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return new ResourceLocation("fiskheroes", "textures/models/smoke_pellet.png");
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntitySmokePellet)entity, x, y, z, f, partialTicks);
   }
}
