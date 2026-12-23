package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererFirework extends ArrowRenderer {
   public ArrowRendererFirework() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.4F;
         GL11.glPushMatrix();
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.23F, 0.5F, 0.0125F);
         GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
         itemRenderer.renderItem(mc.thePlayer, new ItemStack(Items.fireworks), 0);
         GL11.glPopMatrix();
      }
   }
}
