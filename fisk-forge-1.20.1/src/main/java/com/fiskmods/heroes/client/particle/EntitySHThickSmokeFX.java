package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHThickSmokeFX extends EntitySHSmokeFX {
   public EntitySHThickSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.random.nextFloat() * this.random.nextFloat() * 16.0F + 4.0F;
      this.particleMaxAge = (int)(180.0 / (this.random.nextFloat() * 0.5 + 0.5)) + 2;
      this.particleRed = this.particleGreen = this.particleBlue = this.random.nextFloat() * 0.3F + 0.2F;
      this.noClip = false;
   }

   @Override
   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      }

      this.particleAlpha = 1.0F;
      this.motionY = this.getDeltaMovement().y + 0.002 / this.particleScale * this.random.nextFloat();
      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      double d = 0.95;
      this.getDeltaMovement().x *= d;
      this.getDeltaMovement().y *= d;
      this.getDeltaMovement().z *= d;
      this.particleScale = this.particleScale - this.particleScale / this.particleMaxAge;
      if (this.onGround) {
         this.getDeltaMovement().x *= 0.7;
         this.getDeltaMovement().z *= 0.7;
      }
   }
}
