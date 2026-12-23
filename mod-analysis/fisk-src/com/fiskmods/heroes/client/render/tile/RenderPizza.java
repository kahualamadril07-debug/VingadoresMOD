package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderPizza extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/pizza.png");
   public static final ModelPizza MODEL = new ModelPizza();

   public RenderPizza() {
   }

   public void render(TileEntityPizza tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.func_145831_w() != null) {
         metadata = tile.func_145832_p();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      this.func_147499_a(TEXTURE);
      MODEL.render(metadata & 7, 0.0625F);
      GL11.glPopMatrix();
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityPizza)tile, x, y, z, partialTicks);
   }
}
