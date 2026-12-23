package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.tile.ModelSuitFabricator;
import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.BufferUtils;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderSuitFabricator extends TileEntitySpecialRenderer {
   private static final ResourceLocation[] TEXTURE = new ResourceLocation[2];
   private static final ResourceLocation[] TEXTURE_LIGHTS = new ResourceLocation[2];
   private static final ModelSuitFabricator MODEL = new ModelSuitFabricator();

   public RenderSuitFabricator() {
   }

   public void render(TileEntitySuitFabricator tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.getWorld() != null) {
         metadata = tile.getBlockMetadata();
      }

      if (!BlockSuitFabricator.isFront(metadata)) {
         GL11.glPushMatrix();
         GL11.glTranslatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);
         GL11.glScalef(1.0F, -1.0F, -1.0F);
         GL11.glRotatef(HorizontalDirectionalBlock.getDirection(metadata) * 90 + 180, 0.0F, 1.0F, 0.0F);
         if (BlockSuitFabricator.isVertical(metadata)) {
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         }

         GL11.glPushMatrix();
         GL11.glEnable(3042);
         GL11.glEnable(3008);
         GL11.glBlendFunc(770, 771);
         GL11.glDisable(2884);
         GL11.glTranslatef(0.0F, -1.0F, 0.0F);
         this.bindTexture(TEXTURE[tile.isCosmic() ? 1 : 0]);
         MODEL.render(0.0625F);
         GL11.glDisable(2896);
         SHRenderHelper.setLighting(15728880);
         this.bindTexture(TEXTURE_LIGHTS[tile.isCosmic() ? 1 : 0]);
         MODEL.render(0.0625F);
         SHRenderHelper.resetLighting();
         GL11.glEnable(2896);
         GL11.glEnable(2884);
         GL11.glPopMatrix();
         EntityRenderItemPlayer player = ClientRenderHandler.fakePlayer;
         if (player != null && tile.getWorld() != null) {
            HeroIteration iter = tile.getResult();
            float scale = 0.875F;
            double maxY = 1.75;
            double minX = -0.4375;
            double maxX = 0.4375;
            double minZ = -0.1875;
            double maxZ = 0.25;
            float t1 = SHRenderHelper.interpolate(tile.warmup, tile.prevWarmup);
            boolean flag = false;
            if (tile.isPrinting && iter != null) {
               player.setup(iter, DisplayEntity.Type.FABRICATOR_RESULT);
               flag = true;

               for (int i = 0; i < 4; i++) {
                  player.inventory.armorInventory[3 - i] = iter.createArmor(i);
               }
            } else {
               for (int i = 0; i < 4; i++) {
                  if ((player.inventory.armorInventory[3 - i] = tile.getStackInSlot(12 + i)) != null) {
                     flag = true;
                  }
               }

               player.setup(DisplayEntity.Type.FABRICATOR_RESULT);
            }

            if (flag) {
               GL11.glTranslatef(0.0F, 0.05F, -0.375F);
               if (!tile.isPrinting && t1 < 1.0E-4) {
                  GL11.glPushMatrix();
                  GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glClipPlane(12288, this.newBuffer(maxY, 0.0, -1.0, 0.0));
                  GL11.glClipPlane(12289, this.newBuffer(maxX, -1.0, 0.0, 0.0));
                  GL11.glClipPlane(12290, this.newBuffer(-minX, 1.0, 0.0, 0.0));
                  GL11.glClipPlane(12291, this.newBuffer(maxZ, 0.0, 0.0, -1.0));
                  GL11.glClipPlane(12292, this.newBuffer(-minZ, 0.0, 0.0, 1.0));
                  GL11.glScalef(scale, scale, scale);
                  GL11.glEnable(12288);
                  GL11.glEnable(12289);
                  GL11.glEnable(12290);
                  GL11.glEnable(12291);
                  GL11.glEnable(12292);
                  RenderManager.instance.playerViewY = 180.0F;
                  RenderManager.instance.renderEntityWithPosYaw(player, 0.0, 0.029296875 * scale, 0.0, 0.0F, partialTicks);
                  GL11.glDisable(12288);
                  GL11.glDisable(12289);
                  GL11.glDisable(12290);
                  GL11.glDisable(12291);
                  GL11.glDisable(12292);
                  GL11.glPopMatrix();
               } else {
                  Tessellator tessellator = Tessellator.instance;
                  float ticks = Minecraft.getMinecraft().thePlayer.ticksExisted + partialTicks;
                  float t = tile.isPrinting && tile.printTime <= 1200 ? tile.getPrintProgress(partialTicks) : 1.0F;
                  int color = tile.isCosmic() ? 15428607 : 7851263;
                  int a0 = 127;
                  int a1 = 64;
                  int a2 = 32;
                  int a3 = 127;
                  if (t1 < 1.0F) {
                     a2 = (int)(a2 * t1);
                     a3 = (int)(a3 * (t1 * t1));
                  }

                  double prog = Mth.clamp_double(maxY * t, 0.01, maxY - 0.0);
                  GL11.glPushMatrix();
                  GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glPushMatrix();
                  GL11.glClipPlane(12288, this.newBuffer(prog, 0.0, -1.0, 0.0));
                  GL11.glClipPlane(12289, this.newBuffer(maxX, -1.0, 0.0, 0.0));
                  GL11.glClipPlane(12290, this.newBuffer(-minX, 1.0, 0.0, 0.0));
                  GL11.glClipPlane(12291, this.newBuffer(maxZ, 0.0, 0.0, -1.0));
                  GL11.glClipPlane(12292, this.newBuffer(-minZ, 0.0, 0.0, 1.0));
                  GL11.glClipPlane(12293, this.newBuffer(0.02 - prog, 0.0, 1.0, 0.0));
                  GL11.glScalef(scale, scale, scale);
                  GL11.glEnable(12288);
                  GL11.glEnable(12289);
                  GL11.glEnable(12290);
                  GL11.glEnable(12291);
                  GL11.glEnable(12292);
                  RenderManager.instance.playerViewY = 180.0F;
                  RenderManager.instance.renderEntityWithPosYaw(player, 0.0, 0.029296875 * scale, 0.0, 0.0F, partialTicks);
                  GL11.glEnable(12293);
                  OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
                  GL11.glDisable(3553);
                  OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
                  GL11.glDisable(3553);
                  GL11.glDepthFunc(514);
                  GL11.glDepthMask(false);
                  ModelBipedMultiLayer.colorOverride = SHRenderHelper.getColorFromHex(color);
                  RenderManager.instance.renderEntityWithPosYaw(player, 0.0, 0.029296875 * scale, 0.0, 0.0F, partialTicks);
                  ModelBipedMultiLayer.colorOverride = null;
                  GL11.glDepthFunc(515);
                  GL11.glDisable(12293);
                  GL11.glDisable(12288);
                  GL11.glDisable(12289);
                  GL11.glDisable(12290);
                  GL11.glDisable(12291);
                  GL11.glDisable(12292);
                  GL11.glPopMatrix();
                  prog -= 0.01;
                  OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
                  GL11.glDisable(3553);
                  OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
                  GL11.glDisable(3553);
                  GL11.glDisable(2896);
                  GL11.glDisable(2884);
                  GL11.glEnable(3042);
                  GL11.glAlphaFunc(516, 0.003921569F);
                  GL11.glBlendFunc(770, 32772);
                  GL11.glShadeModel(7425);
                  GL11.glDepthMask(false);
                  tessellator.startDrawingQuads();
                  tessellator.setColorRGBA_I(color, a3);
                  tessellator.addVertex(minX, prog, maxZ);
                  tessellator.setColorRGBA_I(color, a2);
                  tessellator.addVertex(0.0, prog, maxZ);
                  tessellator.addVertex(0.0, prog, minZ);
                  tessellator.setColorRGBA_I(color, a3);
                  tessellator.addVertex(minX, prog, minZ);
                  tessellator.draw();
                  tessellator.startDrawingQuads();
                  tessellator.setColorRGBA_I(color, a2);
                  tessellator.addVertex(0.0, prog, maxZ);
                  tessellator.setColorRGBA_I(color, a3);
                  tessellator.addVertex(maxX, prog, maxZ);
                  tessellator.addVertex(maxX, prog, minZ);
                  tessellator.setColorRGBA_I(color, a2);
                  tessellator.addVertex(0.0, prog, minZ);
                  tessellator.draw();
                  if (t1 > 0.0F) {
                     t1 = Math.min(t1 * 2.0F, 1.0F);
                     double srcX = 0.0;
                     double srcZ = 0.08125;
                     double dstX = FiskMath.lerp(minX, maxX, (1.0 + Math.sin(ticks / 0.25 * Math.PI) * t1) / 2.0);
                     double dstY = FiskMath.lerp(minZ, maxZ, (1.0 + Math.sin((ticks / 0.25 + 0.5) * Math.PI) * t1) / 2.0);
                     prog = FiskMath.lerp(maxY, prog, t1);
                     maxY += 0.03125;
                     tessellator.startDrawing(4);
                     tessellator.setColorRGBA_I(color, a0);
                     tessellator.addVertex(srcX, maxY, srcZ);
                     tessellator.setColorRGBA_I(color, a1);
                     tessellator.addVertex(FiskMath.lerp(srcX, minX, t1), prog, dstY);
                     tessellator.addVertex(FiskMath.lerp(srcX, maxX, t1), prog, dstY);
                     tessellator.setColorRGBA_I(color, a0);
                     tessellator.addVertex(srcX, maxY, srcZ);
                     tessellator.setColorRGBA_I(color, a1);
                     tessellator.addVertex(dstX, prog, FiskMath.lerp(srcX, minZ, t1));
                     tessellator.addVertex(dstX, prog, FiskMath.lerp(srcX, maxZ, t1));
                     tessellator.draw();
                  }

                  GL11.glDepthMask(true);
                  GL11.glShadeModel(7424);
                  GL11.glBlendFunc(770, 771);
                  GL11.glAlphaFunc(516, 0.1F);
                  GL11.glDisable(3042);
                  GL11.glEnable(2884);
                  GL11.glEnable(2896);
                  GL11.glEnable(3553);
                  OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
                  GL11.glEnable(3553);
                  OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
                  GL11.glPopMatrix();
               }
            }
         }

         GL11.glPopMatrix();
      }
   }

   private DoubleBuffer newBuffer(double offset, double x, double y, double z) {
      DoubleBuffer buf = BufferUtils.createDoubleBuffer(8).put(new double[]{x, y, z, offset});
      ((Buffer)buf).flip();
      return buf;
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntitySuitFabricator)tile, x, y, z, partialTicks);
   }

   static {
      for (int i = 0; i < 2; i++) {
         String s = i == 0 ? "" : "cosmic_";
         TEXTURE[i] = new ResourceLocation("fiskheroes", "textures/models/tiles/" + s + "suit_fabricator.png");
         TEXTURE_LIGHTS[i] = new ResourceLocation("fiskheroes", "textures/models/tiles/" + s + "suit_fabricator_lights.png");
      }
   }
}
