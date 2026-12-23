package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererExplosive extends ArrowRenderer {
   public ArrowRendererExplosive() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      float f = 0.1F;
      GL11.glPushMatrix();
      GL11.glScalef(f, f, f);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);

      for (int i = 0; i < 3; i++) {
         GL11.glTranslatef(-1.0F, 0.0F, 0.0F);
         itemRenderer.renderItem(mc.thePlayer, new ItemStack(Blocks.tnt), 0);
      }

      GL11.glPopMatrix();
   }
}
