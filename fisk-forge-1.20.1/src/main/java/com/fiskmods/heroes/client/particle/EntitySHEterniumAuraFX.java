package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHEterniumAuraFX extends EntityFX {
   private final double originX;
   private final double originY;
   private final double originZ;
   private final int direction;

   public EntitySHEterniumAuraFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleRed = 0.5F + this.random.nextFloat() * 0.5F;
      this.particleGreen = this.random.nextFloat() * 0.4F;
      this.particleBlue = 0.9F + this.random.nextFloat() * 0.1F;
      this.originX = x;
      this.originY = y;
      this.originZ = z;
      this.setParticleTextureIndex(0);
      this.refreshDimensions(0.02F, 0.02F);
      this.particleScale = this.particleScale * (this.random.nextFloat() * 0.6F + 0.5F);
      this.particleMaxAge = (int)(20.0 / (Math.random() * 0.8 + 0.2));
      this.direction = this.random.nextInt(2) * 2 - 1;
      this.noClip = true;
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      float f = (this.particleMaxAge - this.particleAge) / 8.0F * this.direction;
      float f1 = 0.75F;
      this.posX = this.originX + Mth.cos(f) * f1;
      this.posY = this.originY + Mth.sin(f * 100.0F) * f1 / 2.0F;
      this.posZ = this.originZ + Mth.sin(f) * f1;
      if (++this.particleAge > this.particleMaxAge) {
         this.discard();
      }
   }
}
