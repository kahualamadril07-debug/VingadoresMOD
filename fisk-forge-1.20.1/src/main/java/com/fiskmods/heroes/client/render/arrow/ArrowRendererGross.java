package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererGross extends ArrowRenderer {
   public ArrowRendererGross() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.21F;
         GL11.glPushMatrix();
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);

         for (int i = 0; i < 5; i++) {
            GL11.glPushMatrix();
            GL11.glRotatef(i * i * 137, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(1.0F, 1.0F, 1.5F);
            GL11.glTranslatef(0.1125F, 0.4F - i * 0.06F, 0.01F);
            GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(scale, scale, scale);
            itemRenderer.renderItem(mc.thePlayer, new ItemStack(Items.nether_wart), 0);
            GL11.glPopMatrix();
         }

         GL11.glPopMatrix();
      }
   }
}
