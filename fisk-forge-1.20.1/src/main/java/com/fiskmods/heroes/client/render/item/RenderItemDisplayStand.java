package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IItemRenderer;
import com.fiskmods.heroes.common.compat.ItemRenderType;
import com.fiskmods.heroes.common.compat.IItemRenderer.ItemRendererHelper;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderItemDisplayStand implements IItemRenderer {
   INSTANCE;

   private final TileEntityDisplayStand tile = new TileEntityDisplayStand();

   RenderItemDisplayStand() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      float scale = 0.6F;
      GL11.glScalef(scale, scale, scale);
      if (type != ItemRenderType.ENTITY && type != ItemRenderType.INVENTORY) {
         if (type == ItemRenderType.EQUIPPED) {
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
         } else {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
         }

         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      } else {
         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
      }

      Block block = Block.getBlockFromItem(stack.getItem());
      if (data.length > 0 && data[0] instanceof RenderBlocks) {
         ((RenderBlocks)data[0]).renderBlockAsItem(block, stack.getDamageValue(), 1.0F);
      }

      this.tile.blockType = block;
      this.tile.setColor(stack.getDamageValue());
      TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, -0.5, -0.5, -0.5, 0.0F);
   }
}
