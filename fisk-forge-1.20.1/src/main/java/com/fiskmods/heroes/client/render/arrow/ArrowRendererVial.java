package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.PotionHelper;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererVial extends ArrowRenderer {
   public ArrowRendererVial() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      ItemStack potion = ItemTrickArrow.getItem(arrow.getArrowItem());
      if (potion != null && !inQuiver) {
         float scale = 0.3F;
         potion = potion.copy();
         potion.setMetadata(potion.getDamageValue() & -16385 | 8192);
         GL11.glPushMatrix();
         GL11.glScalef(scale, scale, scale);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.58F, -2.3F, 0.035F);
         GL11.glRotatef(-335.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
         int rgb = PotionHelper.func_77915_a(potion.getDamageValue(), false);
         float r = (rgb >> 16 & 0xFF) / 255.0F;
         float g = (rgb >> 8 & 0xFF) / 255.0F;
         float b = (rgb & 0xFF) / 255.0F;
         GL11.glColor3f(r, g, b);
         itemRenderer.renderItem(mc.player, potion, 0);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         itemRenderer.renderItem(mc.player, potion, 1);
         GL11.glPopMatrix();
      }
   }
}
