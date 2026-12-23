package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelPizzaBox;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderPizzaBox extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/pizza_box.png");
   public static final ModelPizzaBox MODEL = new ModelPizzaBox();

   public RenderPizzaBox() {
   }

   public void render(TileEntityPizzaBox tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.getWorld() != null) {
         metadata = tile.getBlockMetadata();
      }

      float t = SHRenderHelper.interpolate(tile.lidOpenTimer, tile.prevLidOpenTimer);
      t = 1.0F - t;
      t = 1.0F - t * t;
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 0.02F, (float)z + 0.5F);
      GL11.glRotatef(tile.rotation * 90, 0.0F, 1.0F, 0.0F);
      if (metadata < 8) {
         this.bindTexture(RenderPizza.TEXTURE);
         RenderPizza.MODEL.render(metadata & 7, 0.0625F);
      }

      this.bindTexture(TEXTURE);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glTranslatef(0.0F, 0.01F, 0.0F);
      GL11.glEnable(2884);
      MODEL.render(t, 0.0625F);
      GL11.glDisable(2884);
      GL11.glPopMatrix();
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityPizzaBox)tile, x, y, z, partialTicks);
   }
}
