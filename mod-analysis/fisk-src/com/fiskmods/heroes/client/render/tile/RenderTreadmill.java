package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelTreadmill;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderTreadmill extends TileEntitySpecialRenderer {
   private final ResourceLocation texture = new ResourceLocation("fiskheroes", "textures/models/tiles/treadmill.png");
   private final ModelTreadmill model = new ModelTreadmill();

   public RenderTreadmill() {
   }

   public void render(TileEntityTreadmill tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.func_145831_w() != null) {
         metadata = tile.func_145832_p();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);
      GL11.glRotatef(metadata * 90 + 180, 0.0F, 1.0F, 0.0F);
      if (metadata < 8) {
         float scale = 1.225F;
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -0.275F, 0.1F);
         this.func_147499_a(this.texture);
         this.model.render(tile);
      }

      GL11.glPopMatrix();
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityTreadmill)tile, x, y, z, partialTicks);
   }
}
