package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IItemRenderer;
import com.fiskmods.heroes.common.compat.ItemRenderType;
import com.fiskmods.heroes.common.compat.IItemRenderer.ItemRendererHelper;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderItemBulletPress implements IItemRenderer {
   INSTANCE;

   private final TileEntityBulletPress tile = new TileEntityBulletPress();

   RenderItemBulletPress() {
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

      this.tile.blockType = Block.getBlockFromItem(stack.getItem());
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, -0.5, -0.5, -0.5, 0.0F);
   }
}
