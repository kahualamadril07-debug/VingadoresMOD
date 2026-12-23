package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.entity.projectile.EntityFireBlast;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderFireBlast extends Render {
   public RenderFireBlast() {
   }

   public void doRender(EntityFireBlast entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      render(0.25F, entity.ticksExisted + partialTicks);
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

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityFireBlast)entity, x, y, z, f, partialTicks);
   }
}
