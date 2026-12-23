package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererPufferfish extends ArrowRenderer {
   public final boolean isExplosive;

   public ArrowRendererPufferfish(boolean explosive) {
      this.isExplosive = explosive;
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.21F;
         GL11.glPushMatrix();
         GL11.glScalef(1.0F, 1.0F, 2.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef(0.1125F, 0.59F, 0.01F);
         GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
         itemRenderer.renderItem(mc.thePlayer, new ItemStack(Items.fish, 1, 3), 0);
         GL11.glPopMatrix();
         if (this.isExplosive) {
            scale = 0.1F;
            GL11.glPushMatrix();
            GL11.glScalef(scale, scale, scale);
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);

            for (int i = 0; i < 3; i++) {
               GL11.glTranslatef(-1.0F, 0.0F, 0.0F);
               itemRenderer.renderItem(mc.thePlayer, new ItemStack(Blocks.tnt), 0);
            }

            GL11.glPopMatrix();
         }
      }
   }
}
