package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHFireworkBackgroundFX extends EntityFX {
   public EntitySHFireworkBackgroundFX(Level world, double x, double y, double z, double r, double g, double b) {
      super(world, x, y, z);
      this.particleMaxAge = 6;
      this.particleScale = 3.0F;
      this.setRBGColorF((float)r, (float)g, (float)b);
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f1, float f2, float f3, float f4, float f5) {
      float minU = 0.25F;
      float maxU = minU + 0.25F;
      float minV = 0.125F;
      float maxV = minV + 0.25F;
      float f10 = this.particleScale * Mth.sin((this.particleAge + partialTicks - 1.0F) / this.particleMaxAge * (float) Math.PI);
      this.particleAlpha = 0.8F - (this.particleAge + partialTicks - 1.0F) / this.particleMaxAge;
      float x = (float)(this.prevPosX + (this.posX - this.prevPosX) * partialTicks - interpPosX);
      float y = (float)(this.prevPosY + (this.posY - this.prevPosY) * partialTicks - interpPosY);
      float z = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * partialTicks - interpPosZ);
      tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      tessellator.addVertexWithUV(x - f1 * f10 - f4 * f10, y - f2 * f10, z - f3 * f10 - f5 * f10, maxU, maxV);
      tessellator.addVertexWithUV(x - f1 * f10 + f4 * f10, y + f2 * f10, z - f3 * f10 + f5 * f10, maxU, minV);
      tessellator.addVertexWithUV(x + f1 * f10 + f4 * f10, y + f2 * f10, z + f3 * f10 + f5 * f10, minU, minV);
      tessellator.addVertexWithUV(x + f1 * f10 - f4 * f10, y - f2 * f10, z + f3 * f10 - f5 * f10, minU, maxV);
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }
}
