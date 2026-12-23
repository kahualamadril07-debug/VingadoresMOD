package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.entity.projectile.EntityColdBall;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderColdBall extends Render {
   public RenderColdBall() {
   }

   public void doRender(EntityColdBall entity, double x, double y, double z, float f, float partialTicks) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      render(0.25F, entity.ticksExisted + partialTicks);
      GL11.glPopMatrix();
   }

   public static void render(float scale, float ticks) {
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glBlendFunc(770, 32772);
      SHRenderHelper.setLighting(15728880);
      Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      GL11.glColor4f(0.25F, 0.5F, 1.0F, 0.75F);

      for (int i = 0; i < 10; i++) {
         float f = ticks * 2.0F + i * 10000;
         GL11.glPushMatrix();
         GL11.glRotatef(f, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(f, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(f, 0.0F, 0.0F, 1.0F);
         SHRenderHooks.renderFire(Blocks.packed_ice.getIcon(0, 0), Blocks.ice.getIcon(0, 0), scale, 1.0F);
         GL11.glPopMatrix();
      }

      SHRenderHelper.resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityColdBall)entity, x, y, z, f, partialTicks);
   }
}
