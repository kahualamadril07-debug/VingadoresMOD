package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelTreadmill;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderTreadmill extends TileEntitySpecialRenderer {
   private final ResourceLocation texture = new ResourceLocation("fiskheroes", "textures/models/tiles/treadmill.png");
   private final ModelTreadmill model = new ModelTreadmill();

   public RenderTreadmill() {
   }

   public void render(TileEntityTreadmill tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.getWorld() != null) {
         metadata = tile.getBlockMetadata();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);
      GL11.glRotatef(metadata * 90 + 180, 0.0F, 1.0F, 0.0F);
      if (metadata < 8) {
         float scale = 1.225F;
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -0.275F, 0.1F);
         this.bindTexture(this.texture);
         this.model.render(tile);
      }

      GL11.glPopMatrix();
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityTreadmill)tile, x, y, z, partialTicks);
   }
}
