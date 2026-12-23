package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.item.ModelFreezeGrenade;
import com.fiskmods.heroes.common.entity.projectile.EntityFreezeGrenade;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderFreezeGrenade extends Render {
   private ModelFreezeGrenade model = new ModelFreezeGrenade();

   public RenderFreezeGrenade() {
   }

   public void render(EntityFreezeGrenade entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      float f1 = entity.ticksExisted + partialTicks;
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw), 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch) - f1 * 20.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, 0.025F, 0.0F);
      float scale = 0.5F;
      GL11.glScalef(scale, -scale, -scale);
      this.bindEntityTexture(entity);
      this.model.render();
      this.bindTexture(new ResourceLocation("fiskheroes", "textures/models/freeze_grenade_lights.png"));
      GL11.glDisable(2896);
      SHRenderHelper.setLighting(15728880);
      this.model.render();
      SHRenderHelper.resetLighting();
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return new ResourceLocation("fiskheroes", "textures/models/freeze_grenade.png");
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntityFreezeGrenade)entity, x, y, z, f, partialTicks);
   }
}
