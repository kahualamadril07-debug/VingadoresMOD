package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.render.entity.projectile.RenderGrapplingHook;
import com.fiskmods.heroes.common.entity.arrow.EntityDetonatorArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererDetonator extends ArrowRendererExplosive {
   public ArrowRendererDetonator() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      MODEL.arrowHeadBase.showModel = false;
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      MODEL.arrowHeadBase.showModel = true;
      float scale = 0.75F;
      GL11.glScalef(scale, scale, scale);
      GL11.glTranslatef(0.0F, -1.0F, 0.0F);
      if (!inQuiver) {
         float f = 1.0F;
         if (arrow instanceof EntityDetonatorArrow) {
            EntityDetonatorArrow entity = (EntityDetonatorArrow)arrow;
            f = SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer);
         }

         mc.getTextureManager().bindTexture(RenderGrapplingHook.TEXTURE);
         RenderGrapplingHook.MODEL.render(f);
      }
   }
}
