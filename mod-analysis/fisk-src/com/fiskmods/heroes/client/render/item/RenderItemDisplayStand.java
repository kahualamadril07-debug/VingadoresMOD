package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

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

      Block block = Block.func_149634_a(stack.func_77973_b());
      if (data.length > 0 && data[0] instanceof RenderBlocks) {
         ((RenderBlocks)data[0]).func_147800_a(block, stack.func_77960_j(), 1.0F);
      }

      this.tile.field_145854_h = block;
      this.tile.setColor(stack.func_77960_j());
      TileEntityRendererDispatcher.field_147556_a.func_147549_a(this.tile, -0.5, -0.5, -0.5, 0.0F);
   }
}
