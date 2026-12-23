package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemSuitFabricator implements IItemRenderer {
   NORMAL,
   COSMIC;

   private final TileEntitySuitFabricator tile = new TileEntitySuitFabricator();

   RenderItemSuitFabricator() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
      float scale = 0.65F;
      GL11.glScalef(scale, scale, scale);
      if (type != ItemRenderType.ENTITY && type != ItemRenderType.INVENTORY) {
         if (type == ItemRenderType.EQUIPPED) {
            GL11.glTranslatef(1.0F, 0.5F, 1.0F);
         } else {
            GL11.glTranslatef(0.5F, 1.0F, 1.0F);
         }

         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      } else {
         GL11.glTranslatef(0.5F, 0.0F, 0.0F);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      }

      this.tile.blockType = Block.getBlockFromItem(stack.getItem());
      TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, -0.5, -0.5, -0.5, 0.0F);
   }
}
