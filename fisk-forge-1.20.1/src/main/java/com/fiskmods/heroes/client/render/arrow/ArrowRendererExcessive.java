package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererExcessive extends ArrowRenderer {
   public ArrowRendererExcessive() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.5F;
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0625F, 0.55F, 0.0125F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.1125F, 0.59F, 0.01F);
         GL11.glRotatef(-380.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
         itemRenderer.renderItem(mc.thePlayer, new ItemStack(Items.golden_sword), 0);
         GL11.glPopMatrix();
      }
   }
}
