package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Render;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class RenderTrickArrow extends Render {
   public RenderTrickArrow() {
   }

   public void renderArrow(EntityTrickArrow arrow, double x, double y, double z, float f, float partialTicks) {
      ArrowRenderer arrowRenderer = ArrowRenderer.get(ArrowType.getArrowById(arrow.getArrowId()));
      boolean inEntity = partialTicks >= 85.0F;
      if (inEntity) {
         partialTicks -= 85.0F;
      } else {
         arrowRenderer.preRender(arrow, x, y, z, partialTicks, false);
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(arrow.prevRotationYaw + (arrow.rotationYaw - arrow.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(arrow.prevRotationPitch + (arrow.rotationPitch - arrow.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GL11.glEnable(2896);
      GL11.glEnable(32826);
      float f11 = arrow.arrowShake - partialTicks;
      if (f11 > 0.0F) {
         float f12 = -Mth.sin(f11 * 3.0F) * f11;
         GL11.glRotatef(f12, 0.0F, 0.0F, 1.0F);
      }

      GL11.glDisable(32826);
      if (inEntity) {
         GL11.glTranslatef(0.0F, 0.1F, 0.0F);
      } else {
         GL11.glTranslatef(0.0F, 0.5F, 0.0F);
      }

      if (arrowRenderer != null) {
         GL11.glRotatef(-SHRenderHelper.interpolate(arrow.spinTime, arrow.prevSpinTime) * 32.0F, 0.0F, 1.0F, 0.0F);
         arrowRenderer.render(arrow, x, y, z, partialTicks, false);
      }

      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.renderArrow((EntityTrickArrow)entity, x, y, z, f, partialTicks);
   }
}
