package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public abstract class EntitySHSmokeFX extends EntityFX {
   public EntitySHSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.motionY = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.motionZ = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.particleRed = this.particleGreen = this.particleBlue = this.random.nextFloat() * 0.3F + 0.7F;
      this.particleScale = this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F;
      this.particleMaxAge = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   protected void refreshDimensions(float width, float height) {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      super.refreshDimensions(width, height);
      this.setPos(x, y, z);
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      }

      this.getDeltaMovement().y += 0.004;
      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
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
