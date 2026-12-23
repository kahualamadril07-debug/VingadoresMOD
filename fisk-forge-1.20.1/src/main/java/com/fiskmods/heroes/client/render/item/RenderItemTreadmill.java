package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemTreadmill implements IItemRenderer {
   INSTANCE;

   private final TileEntityTreadmill tile = new TileEntityTreadmill();

   RenderItemTreadmill() {
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      float scale = 0.6F;
      GL11.glScalef(scale, scale, scale);
      if (type == ItemRenderType.INVENTORY) {
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, 0.0, -1.0, -0.5, 0.0F);
      } else if (type == ItemRenderType.ENTITY) {
         TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, -0.5, -0.5, -1.0, 0.0F);
      } else if (type == ItemRenderType.EQUIPPED) {
         TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, 0.5, 0.5, -0.5, 0.0F);
      } else if (type == ItemRenderType.EQUIPPED_FIRST_PERSON || type == ItemRenderType.FIRST_PERSON_MAP) {
         TileEntityRendererDispatcher.instance.renderTileEntityAt(this.tile, 0.5, 0.75, 0.5, 0.0F);
      }
   }
}
