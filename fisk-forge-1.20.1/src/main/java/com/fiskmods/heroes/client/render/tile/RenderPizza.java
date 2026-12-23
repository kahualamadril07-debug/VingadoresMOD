package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderPizza extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/pizza.png");
   public static final ModelPizza MODEL = new ModelPizza();

   public RenderPizza() {
   }

   public void render(TileEntityPizza tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.getWorld() != null) {
         metadata = tile.getBlockMetadata();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      this.bindTexture(TEXTURE);
      MODEL.render(metadata & 7, 0.0625F);
      GL11.glPopMatrix();
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityPizza)tile, x, y, z, partialTicks);
   }
}
