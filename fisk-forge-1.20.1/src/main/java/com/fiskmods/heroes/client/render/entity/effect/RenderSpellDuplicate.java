package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.RenderManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderSpellDuplicate extends Render {
   public RenderSpellDuplicate() {
   }

   private void render(EntitySpellDuplicate entity, double x, double y, double z, float f, float partialTicks) {
      LivingEntity owner = entity.getOwner();
      if (owner != null) {
         boolean flag = RenderManager.debugBoundingBox;
         float f1 = this.renderManager.playerViewY;
         float f2 = entity.getMirroredRotation(partialTicks);
         if (entity.deathTime > 0) {
            GL11.glColorMask(false, entity.deathTime >= 2, true, true);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef((float)x, (float)y + owner.yOffset, (float)z);
         GL11.glRotatef(f2, 0.0F, 1.0F, 0.0F);
         this.renderManager.playerViewY += f2;
         RenderManager.debugBoundingBox = false;
         RenderManager.instance.renderEntityWithPosYaw(owner, 0.0, 0.0, 0.0, f, partialTicks);
         RenderManager.debugBoundingBox = flag;
         this.renderManager.playerViewY = f1;
         GL11.glColorMask(true, true, true, true);
         GL11.glPopMatrix();
      }
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntitySpellDuplicate)entity, x, y, z, f, partialTicks);
   }
}
