package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelBulletPress;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderBulletPress extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/bullet_press.png");
   public static final ModelBulletPress MODEL = new ModelBulletPress();

   public RenderBulletPress() {
   }

   public void render(TileEntityBulletPress tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.getWorld() != null) {
         metadata = tile.getBlockMetadata();
      }

      float f = SHRenderHelper.interpolate(tile.pressAmount, tile.prevPressAmount);
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glRotatef(metadata * 90, 0.0F, 1.0F, 0.0F);
      this.bindTexture(TEXTURE);
      MODEL.render(f, 0.0625F);
      if (tile.getWorld() != null) {
         int progress = SHClientUtils.getBlockDestroyProgress(
            t -> t.apply(tile.xCoord, tile.yCoord, tile.zCoord)
               .or(t.apply(tile.xCoord, tile.yCoord + 1, tile.zCoord))
         );
         if (progress >= 0) {
            OpenGlHelper.glBlendFunc(774, 768, 1, 0);
            this.bindTexture(new ResourceLocation(String.format("textures/blocks/destroy_stage_%s.png", progress)));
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

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityBulletPress)tile, x, y, z, partialTicks);
   }
}
