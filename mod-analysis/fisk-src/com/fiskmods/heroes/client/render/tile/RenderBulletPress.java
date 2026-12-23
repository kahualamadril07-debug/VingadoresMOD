package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelBulletPress;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBulletPress extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/bullet_press.png");
   public static final ModelBulletPress MODEL = new ModelBulletPress();

   public RenderBulletPress() {
   }

   public void render(TileEntityBulletPress tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.func_145831_w() != null) {
         metadata = tile.func_145832_p();
      }

      float f = SHRenderHelper.interpolate(tile.pressAmount, tile.prevPressAmount);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glRotatef(metadata * 90, 0.0F, 1.0F, 0.0F);
      this.func_147499_a(TEXTURE);
      MODEL.render(f, 0.0625F);
      if (tile.func_145831_w() != null) {
         int progress = SHClientUtils.getBlockDestroyProgress(
            t -> t.apply(tile.field_145851_c, tile.field_145848_d, tile.field_145849_e)
               .or(t.apply(tile.field_145851_c, tile.field_145848_d + 1, tile.field_145849_e))
         );
         if (progress >= 0) {
            OpenGlHelper.func_148821_a(774, 768, 1, 0);
            this.func_147499_a(new ResourceLocation(String.format("textures/blocks/destroy_stage_%s.png", progress)));
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            GL11.glPushMatrix();
            GL11.glEnable(32823);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(3008);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.25F, 0.0F);
            GL11.glScalef(8.0F, 8.0F, 8.0F);
            GL11.glMatrixMode(5888);
            MODEL.render(f, 0.0625F);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
            GL11.glDisable(3008);
            GL11.glDisable(32823);
            GL11.glEnable(3008);
            GL11.glBlendFunc(770, 771);
            GL11.glPopMatrix();
         }
      }

      GL11.glPopMatrix();
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityBulletPress)tile, x, y, z, partialTicks);
   }
}
