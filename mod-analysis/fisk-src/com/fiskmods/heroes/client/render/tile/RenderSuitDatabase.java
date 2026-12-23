package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderSuitDatabase extends TileEntitySpecialRenderer {
   public RenderSuitDatabase() {
   }

   public void render(TileEntitySuitDatabase tile, double x, double y, double z, float partialTicks) {
      float f = SHRenderHelper.interpolate(tile.openTimer, tile.prevOpenTimer);
      if (f > 0.0F) {
         Tessellator tessellator = Tessellator.field_78398_a;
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
         tessellator.func_78382_b();
         tessellator.func_78384_a(c, alphaMin);
         tessellator.func_78377_a(x + max, y + h, z + max);
         tessellator.func_78377_a(x + 1.0 - max, y + h, z + max);
         tessellator.func_78384_a(c, alphaMax);
         tessellator.func_78377_a(x + 1.0 - min, y, z + min);
         tessellator.func_78377_a(x + min, y, z + min);
         tessellator.func_78377_a(x + 1.0 - min, y, z + 1.0 - min);
         tessellator.func_78384_a(c, alphaMin);
         tessellator.func_78377_a(x + 1.0 - max, y + h, z + 1.0 - max);
         tessellator.func_78377_a(x + max, y + h, z + 1.0 - max);
         tessellator.func_78384_a(c, alphaMax);
         tessellator.func_78377_a(x + min, y, z + 1.0 - min);
         tessellator.func_78377_a(x + min, y, z + 1.0 - min);
         tessellator.func_78384_a(c, alphaMin);
         tessellator.func_78377_a(x + max, y + h, z + 1.0 - max);
         tessellator.func_78377_a(x + max, y + h, z + max);
         tessellator.func_78384_a(c, alphaMax);
         tessellator.func_78377_a(x + min, y, z + min);
         tessellator.func_78384_a(c, alphaMin);
         tessellator.func_78377_a(x + 1.0 - max, y + h, z + max);
         tessellator.func_78377_a(x + 1.0 - max, y + h, z + 1.0 - max);
         tessellator.func_78384_a(c, alphaMax);
         tessellator.func_78377_a(x + 1.0 - min, y, z + 1.0 - min);
         tessellator.func_78377_a(x + 1.0 - min, y, z + min);
         tessellator.func_78381_a();
         SHRenderHelper.finishRenderLightning();
         GL11.glEnable(2884);
      }
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntitySuitDatabase)tile, x, y, z, partialTicks);
   }
}
