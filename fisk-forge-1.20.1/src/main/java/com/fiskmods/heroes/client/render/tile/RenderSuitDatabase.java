package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderSuitDatabase extends TileEntitySpecialRenderer {
   public RenderSuitDatabase() {
   }

   public void render(TileEntitySuitDatabase tile, double x, double y, double z, float partialTicks) {
      float f = SHRenderHelper.interpolate(tile.openTimer, tile.prevOpenTimer);
      if (f > 0.0F) {
         Tessellator tessellator = Tessellator.instance;
         f = FiskMath.curve(f);
         float min = 0.1875F;
         float max = FiskMath.lerp(0.5F, -0.375F, f);
         float h = f * 0.75F;
         y++;
         int c = 6340607;
         int alphaMin = 0;
         int alphaMax = Math.round(96.0F * f);
         GL11.glDisable(2884);
         SHRenderHelper.setupRenderLightning();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_I(c, alphaMin);
         tessellator.addVertex(x + max, y + h, z + max);
         tessellator.addVertex(x + 1.0 - max, y + h, z + max);
         tessellator.setColorRGBA_I(c, alphaMax);
         tessellator.addVertex(x + 1.0 - min, y, z + min);
         tessellator.addVertex(x + min, y, z + min);
         tessellator.addVertex(x + 1.0 - min, y, z + 1.0 - min);
         tessellator.setColorRGBA_I(c, alphaMin);
         tessellator.addVertex(x + 1.0 - max, y + h, z + 1.0 - max);
         tessellator.addVertex(x + max, y + h, z + 1.0 - max);
         tessellator.setColorRGBA_I(c, alphaMax);
         tessellator.addVertex(x + min, y, z + 1.0 - min);
         tessellator.addVertex(x + min, y, z + 1.0 - min);
         tessellator.setColorRGBA_I(c, alphaMin);
         tessellator.addVertex(x + max, y + h, z + 1.0 - max);
         tessellator.addVertex(x + max, y + h, z + max);
         tessellator.setColorRGBA_I(c, alphaMax);
         tessellator.addVertex(x + min, y, z + min);
         tessellator.setColorRGBA_I(c, alphaMin);
         tessellator.addVertex(x + 1.0 - max, y + h, z + max);
         tessellator.addVertex(x + 1.0 - max, y + h, z + 1.0 - max);
         tessellator.setColorRGBA_I(c, alphaMax);
         tessellator.addVertex(x + 1.0 - min, y, z + 1.0 - min);
         tessellator.addVertex(x + 1.0 - min, y, z + min);
         tessellator.draw();
         SHRenderHelper.finishRenderLightning();
         GL11.glEnable(2884);
      }
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntitySuitDatabase)tile, x, y, z, partialTicks);
   }
}
