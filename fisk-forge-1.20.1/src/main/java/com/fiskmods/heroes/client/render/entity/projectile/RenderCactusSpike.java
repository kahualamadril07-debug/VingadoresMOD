package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.ModelSpike;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderCactusSpike extends Render {
   private final ResourceLocation texture = new ResourceLocation("fiskheroes", "textures/blocks/cactus_spike.png");
   private final ModelSpike spike = new ModelSpike(0.085F, 0.8F, 0.125F);

   public RenderCactusSpike() {
   }

   public void renderSpike(EntityCactusSpike entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + entity.height / 2.0F, (float)z);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw) - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch) - 90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(0.0F, -0.1F, 0.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      this.bindTexture(this.texture);
      this.spike.render(0.4F);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderSpike((EntityCactusSpike)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.texture;
   }
}
