package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.model.tile.ModelCreetleJar;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCreetleJar extends TileEntitySpecialRenderer {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tiles/creetle_jar.png");
   public static final ModelCreetleJar MODEL = new ModelCreetleJar();

   public RenderCreetleJar() {
   }

   public void render(TileEntityCreetleJar tile, double x, double y, double z, float partialTicks) {
      int metadata = 0;
      if (tile.getWorld() != null) {
         metadata = tile.getBlockMetadata();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.5F, (float)z + 0.5F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glEnable(2884);
      this.bindTexture(TEXTURE);
      MODEL.render(0.0625F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      GL11.glTranslatef(0.0F, -1.5F, 0.0F);
      EntityCreetle creetle = tile.getCreetle();
      if (creetle != null) {
         float yaw = SHRenderHelper.interpolate(creetle.rotationYaw, creetle.prevRotationYaw);
         float scale = tile.getScale();
         GL11.glPushMatrix();
         GL11.glScalef(scale, scale, scale);
         RenderManager.instance.renderEntityWithPosYaw(creetle, 0.0, 0.0, 0.0, yaw, partialTicks);
         GL11.glPopMatrix();
         if (Minecraft.isGuiEnabled() && tile.getCustomName() != null) {
            MovingObjectPosition mop = Minecraft.getMinecraft().objectMouseOver;
            Render render = RenderManager.instance.getEntityRenderObject(creetle);
            if (render instanceof RendererLivingEntity
               && mop != null
               && mop.blockX == tile.xCoord
               && mop.blockY == tile.yCoord
               && mop.blockZ == tile.zCoord) {
               double dist = creetle.getDistanceSqToEntity(Minecraft.getMinecraft().thePlayer);
               float f = 0.02666667F;
               SHReflection.renderNametag((RendererLivingEntity)render, creetle, 0.0, 0.4, 0.0, tile.getCustomName(), f, dist);
            }
         }
      }

      GL11.glPopMatrix();
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityCreetleJar)tile, x, y, z, partialTicks);
   }
}
