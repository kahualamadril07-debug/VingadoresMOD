package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public abstract class EntitySHTexturedFX extends EntityFX {
   protected float minU;
   protected float minV;
   protected float maxU = 1.0F;
   protected float maxV = 1.0F;

   public EntitySHTexturedFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
   }

   public abstract ResourceLocation getTexture();

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rz, float ryz, float rxy, float rxz) {
      Entity entity = Minecraft.getMinecraft().renderViewEntity;
      EntityFX.interpPosX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
      EntityFX.interpPosY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
      EntityFX.interpPosZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
      float x = (float)(SHRenderHelper.interpolate(this.posX, this.prevPosX) - interpPosX);
      float y = (float)(SHRenderHelper.interpolate(this.posY, this.prevPosY) - interpPosY);
      float z = (float)(SHRenderHelper.interpolate(this.posZ, this.prevPosZ) - interpPosZ);
      float scale = 0.1F * this.particleScale;
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      GL11.glDisable(2884);
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.003921569F);
      RenderHelper.disableStandardItemLighting();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      Minecraft.getMinecraft().getTextureManager().bindTexture(this.getTexture());
      tessellator.startDrawingQuads();
      tessellator.setBrightness(this.getBrightnessForRender(partialTicks));
      tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      tessellator.addVertexWithUV(x - rx * scale - rxy * scale, y - rz * scale, z - ryz * scale - rxz * scale, this.maxU, this.maxV);
      tessellator.addVertexWithUV(x - rx * scale + rxy * scale, y + rz * scale, z - ryz * scale + rxz * scale, this.maxU, this.minV);
      tessellator.addVertexWithUV(x + rx * scale + rxy * scale, y + rz * scale, z + ryz * scale + rxz * scale, this.minU, this.minV);
      tessellator.addVertexWithUV(x + rx * scale - rxy * scale, y - rz * scale, z + ryz * scale - rxz * scale, this.minU, this.maxV);
      tessellator.draw();
      RenderHelper.enableStandardItemLighting();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
   }
}
