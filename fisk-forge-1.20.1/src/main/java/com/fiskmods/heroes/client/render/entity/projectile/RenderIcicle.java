package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.ModelSpike;
import com.fiskmods.heroes.common.entity.projectile.EntityIcicle;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderIcicle extends Render {
   private final ResourceLocation texture = new ResourceLocation("textures/blocks/ice_packed.png");
   private final ModelSpike spike = new ModelSpike(0.07F, 0.6F, 0.25F);

   public RenderIcicle() {
   }

   public void renderIcicle(EntityIcicle entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw) - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch) - 90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -0.2F, 0.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      this.bindTexture(this.texture);
      this.spike.render(1.0F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderIcicle((EntityIcicle)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.texture;
   }
}
