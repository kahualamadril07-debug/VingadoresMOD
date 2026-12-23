package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.render.entity.projectile.RenderFireBlast;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererFireball extends ArrowRendererItemBall {
   public ArrowRendererFireball() {
      super(new ItemStack(Items.fire_charge));
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, -0.65F, 0.0F);
         RenderFireBlast.render(0.2F, arrow.ticksExisted + partialTicks);
         GL11.glPopMatrix();
      }
   }
}
