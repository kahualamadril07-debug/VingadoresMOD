package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHCloudSmokeFX extends EntitySHSmokeFX {
   protected ParticleColors colors;

   public EntitySHCloudSmokeFX(Level world, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.random.nextFloat() * 4.0F + 2.0F;
      this.particleMaxAge = (int)(14.0 / (this.random.nextFloat() * 0.5 + 0.5)) + 2;
      this.colors = new ParticleColors(color, this.random);
      this.noClip = false;
   }

   @Override
   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge > this.particleMaxAge) {
         this.discard();
      }

      float f = (this.particleAge + ClientRenderHandler.renderTick) / this.particleMaxAge;
      f = FiskMath.curveCrests(f * 2.0F);
      this.particleRed = this.colors.red(f);
      this.particleGreen = this.colors.green(f);
      this.particleBlue = this.colors.blue(f);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      double d = 0.9;
      this.getDeltaMovement().x *= d;
      this.getDeltaMovement().y *= d;
      this.getDeltaMovement().z *= d;
      if (this.onGround) {
         this.getDeltaMovement().x *= 0.7;
         this.getDeltaMovement().z *= 0.7;
      }
   }
}
