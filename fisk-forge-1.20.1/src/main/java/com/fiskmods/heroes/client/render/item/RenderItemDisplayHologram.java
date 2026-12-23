package com.fiskmods.heroes.client.render.item;

import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IItemRenderer;
import com.fiskmods.heroes.common.compat.ItemRenderType;
import com.fiskmods.heroes.common.compat.IItemRenderer.ItemRendererHelper;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderItemDisplayHologram implements IItemRenderer {
   INSTANCE;

   RenderItemDisplayHologram() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      if (data.length > 0 && data[0] instanceof RenderBlocks) {
         float scale = 1.3333334F;
         if (type != ItemRenderType.EQUIPPED && type != ItemRenderType.EQUIPPED_FIRST_PERSON) {
            GL11.glTranslatef(0.0F, 0.375F, 0.0F);
         } else {
            GL11.glTranslatef(0.5F, 0.875F, 0.5F);
         }

         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
         GL11.glScalef(1.3333334F, 1.3333334F, 1.3333334F);
         GL11.glTranslatef(0.0F, 0.5F, 0.0F);
         Block block = Block.getBlockFromItem(stack.getItem());
         ((RenderBlocks)data[0]).renderBlockAsItem(block, stack.getDamageValue(), 1.0F);
      }
   }
}
