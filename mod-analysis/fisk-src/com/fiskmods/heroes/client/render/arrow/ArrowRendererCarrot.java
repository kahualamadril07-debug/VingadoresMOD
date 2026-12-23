package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class ArrowRendererCarrot extends ArrowRenderer {
   public ArrowRendererCarrot() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.3F;
         GL11.glPushMatrix();
         GL11.glTranslatef(-0.03F, -0.8F, -0.013F);
         GL11.glScalef(scale, scale, scale);
         GL11.glRotatef(205.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
         itemRenderer.func_78443_a(mc.field_71439_g, new ItemStack(Items.field_151172_bF), 0);
         GL11.glPopMatrix();
      }
   }
}
