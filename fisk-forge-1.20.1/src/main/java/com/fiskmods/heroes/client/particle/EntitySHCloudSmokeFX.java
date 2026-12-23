package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHCloudSmokeFX extends EntitySHSmokeFX {
   protected ParticleColors colors;

   public EntitySHCloudSmokeFX(Level world, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.rand.nextFloat() * 4.0F + 2.0F;
      this.particleMaxAge = (int)(14.0 / (this.rand.nextFloat() * 0.5 + 0.5)) + 2;
      this.colors = new ParticleColors(color, this.rand);
      this.noClip = false;
   }

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (++this.particleAge > this.particleMaxAge) {
         this.setDead();
      }

      float f = (this.particleAge + ClientRenderHandler.renderTick) / this.particleMaxAge;
      f = FiskMath.curveCrests(f * 2.0F);
      this.particleRed = this.colors.red(f);
      this.particleGreen = this.colors.green(f);
      this.particleBlue = this.colors.blue(f);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      double d = 0.9;
      this.motionX *= d;
      this.motionY *= d;
      this.motionZ *= d;
      if (this.onGround) {
         this.motionX *= 0.7;
         this.motionZ *= 0.7;
      }
   }
}
