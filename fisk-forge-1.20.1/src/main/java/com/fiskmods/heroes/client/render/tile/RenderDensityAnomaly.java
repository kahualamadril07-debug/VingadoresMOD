package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ItemRenderer;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.TextureMap;
import com.fiskmods.heroes.client.compat.TextureUtil;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderDensityAnomaly extends TileEntitySpecialRenderer {
   private RenderBlocks renderBlocks;

   public RenderDensityAnomaly() {
   }

   public void render(TileEntityDensityAnomaly tile, double x, double y, double z, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(tile.getBlockMetadata());
      float f = type == BlockDensityAnomaly.CoreType.WHITE ? Mth.clamp_float(tile.gravity / 2.0F, 0.0F, 1.0F) * 5.0F / 16.0F : 0.0F;
      tessellator.startDrawingQuads();
      tessellator.setTranslation(x - tile.xCoord, y - tile.yCoord, z - tile.zCoord);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      this.renderBlocks.setRenderAllFaces(f > 0.0F);
      this.renderBlocks.setRenderBounds(f, f, f, 1.0F - f, 1.0F - f, 1.0F - f);
      BlockDensityAnomaly.renderPass = 1;
      this.renderBlocks.renderStandardBlock(tile.getBlockType(), tile.xCoord, tile.yCoord, tile.zCoord);
      BlockDensityAnomaly.renderPass = 0;
      this.renderBlocks.renderStandardBlock(tile.getBlockType(), tile.xCoord, tile.yCoord, tile.zCoord);
      RenderHelper.disableStandardItemLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3042);
      GL11.glDisable(2884);
      if (Minecraft.isAmbientOcclusionEnabled()) {
         GL11.glShadeModel(7425);
      } else {
         GL11.glShadeModel(7424);
      }

      this.bindTexture(TextureMap.locationBlocksTexture);
      tessellator.draw();
      tessellator.setTranslation(0.0, 0.0, 0.0);
      RenderHelper.enableStandardItemLighting();
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);
      f = 0.5F - f;

      for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
         ItemStack stack = tile.getStackInSlot(dir.ordinal());
         if (stack != null) {
            int passes = stack.getItem().requiresMultipleRenderPasses() ? stack.getItem().getRenderPasses(stack.getMetadata()) : 1;
            this.bindTexture(TextureMap.locationItemsTexture);
            TextureUtil.func_152777_a(false, false, 1.0F);
            GL11.glPushMatrix();
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.0F, dir.offsetY != 0 ? f * dir.offsetY : 0.0F, 0.0F);
            if (dir.offsetY != 0) {
               GL11.glRotatef(90 * dir.offsetY, 1.0F, 0.0F, 0.0F);
            } else {
               GL11.glRotatef(90 * new int[]{0, 0, 2, 0, 3, 1}[dir.ordinal()], 0.0F, 1.0F, 0.0F);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -(dir.offsetY == 0 ? f : 0.0F));

            for (int pass = 0; pass < passes; pass++) {
               IIcon icon = stack.getItem().getIcon(stack, pass);
               if (icon == null) {
                  icon = ((TextureMap)Minecraft.getMinecraft().getTextureManager().getTexture(TextureMap.locationItemsTexture)).getAtlasSprite("missingno");
               }

               SHRenderHelper.applyColorFromItemStack(stack, pass);
               ItemRenderer.renderItemIn2D(
                  tessellator,
                  icon.getMaxU(),
                  icon.getMinV(),
                  icon.getMinU(),
                  icon.getMaxV(),
                  icon.getIconWidth(),
                  icon.getIconHeight(),
                  0.0625F
               );
            }

            GL11.glDisable(32826);
            GL11.glPopMatrix();
            TextureUtil.func_147945_b();
         }
      }

      GL11.glPopMatrix();
   }

   public void onWorldChange(Level world) {
      this.renderBlocks = new RenderBlocks(world);
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityDensityAnomaly)tile, x, y, z, partialTicks);
   }
}
