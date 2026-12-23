package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererCactus extends ArrowRenderer {
   public ArrowRendererCactus() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         GL11.glPushMatrix();
         float f = 0.2F;
         GL11.glScalef(f, f, f);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, 1.4F, 0.0F);

         for (int i = 0; i < 2; i++) {
            GL11.glTranslatef(0.0F, 1.0F, 0.0F);
            itemRenderer.renderItem(mc.thePlayer, new ItemStack(Blocks.cactus), 0);
         }

         GL11.glPopMatrix();
      }
   }
}
