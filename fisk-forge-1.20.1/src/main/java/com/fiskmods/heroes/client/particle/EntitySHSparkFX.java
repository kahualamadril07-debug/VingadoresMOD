package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHSparkFX extends EntityFX {
   public EntitySHSparkFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.motionX = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.motionY = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.motionZ = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.particleRed = 1.0F;
      this.particleGreen = 0.1F + this.random.nextFloat() * 0.5F;
      this.particleBlue = 0.0F;
      this.setParticleTextureIndex(this.random.nextInt(3));
      this.refreshDimensions(0.02F, 0.02F);
      this.particleScale = this.particleScale * (this.random.nextFloat() * 0.5F + 1.0F);
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void onUpdate() {
      super.onUpdate();
      this.getDeltaMovement().y -= 0.05;
   }
}
