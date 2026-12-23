package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHBreachFX extends EntityFX {
   private Vec3Container origin;
   private ParticleColors colors;
   private double destX;
   private double destY;
   private double destZ;
   private float originScale;

   public EntitySHBreachFX(Level world, Vec3Container vec, ParticleColor[] color, double dx, double dy, double dz, float scale) {
      super(world, vec.getX(), vec.getY(), vec.getZ(), 0.0, 0.0, 0.0);
      this.particleMaxAge = 12;
      this.noClip = true;
      this.origin = vec;
      this.prevPosX = this.origin.getX();
      this.prevPosY = this.origin.getY();
      this.prevPosZ = this.origin.getZ();
      this.destX = dx + this.rand.nextFloat() * this.rand.nextFloat() * 0.3;
      this.destY = dy + this.rand.nextFloat() * this.rand.nextFloat() * 0.3;
      this.destZ = dz + this.rand.nextFloat() * this.rand.nextFloat() * 0.3;
      this.colors = new ParticleColors(color, this.rand);
      this.originScale = scale;
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      float f = (float)this.particleAge / this.particleMaxAge;
      f = FiskMath.curveCrests(f * 2.0F);
      this.posX = this.origin.getX() + this.destX * f;
      this.posY = this.origin.getY() + this.destY * f;
      this.posZ = this.origin.getZ() + this.destZ * f;
      this.particleScale = this.originScale * f * 3.0F;
      this.particleRed = this.colors.red(f);
      this.particleGreen = this.colors.green(f);
      this.particleBlue = this.colors.blue(f);
      this.setParticleTextureIndex(Math.round(4.0F + 3.0F * f));
      if (++this.particleAge > this.particleMaxAge + 1) {
         this.setDead();
      }
   }
}
