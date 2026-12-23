package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelGrenade;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderGrenade extends Render {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/grenade.png");
   private static final ModelGrenade MODEL = new ModelGrenade();

   public RenderGrenade() {
   }

   public void render(EntityGrenade entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      float sx = SHRenderHelper.interpolate(entity.spinX, entity.prevSpinX);
      float sy = SHRenderHelper.interpolate(entity.spinY, entity.prevSpinY);
      float f1 = 20.0F;
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw) + sy * f1, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch) + sx * f1, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, 2.8F, 0.0F);
      float scale = 2.0F;
      GL11.glScalef(scale, -scale, -scale);
      this.bindEntityTexture(entity);
      GL11.glDisable(2884);
      MODEL.render();
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return TEXTURE;
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntityGrenade)entity, x, y, z, f, partialTicks);
   }
}
