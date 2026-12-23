package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer;
import com.fiskmods.heroes.client.render.item.weapon.RenderItemCapsShield;
import com.fiskmods.heroes.common.entity.projectile.EntityThrownShield;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderThrownShield extends Render {
   public RenderThrownShield() {
   }

   public void renderShield(EntityThrownShield entity, double x, double y, double z, float f, float partialTicks) {
      TexturePair texture = LiveryRenderer.getLivery(entity.getThrower(), entity.getShooterSuit(), "SHIELD")
         .orElse(TexturePair.of(RenderItemCapsShield.TEXTURE));
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(SHRenderHelper.interpolate(entity.spinTime, entity.prevSpinTime) * 32.0F, 0.0F, 1.0F, 0.0F);
      RenderItemCapsShield.render(entity.getShieldItem(), texture, false);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderShield((EntityThrownShield)entity, x, y, z, f, partialTicks);
   }
}
