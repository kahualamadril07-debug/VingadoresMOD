package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHShadowSmokeFX extends EntitySHCloudSmokeFX {
   private static final ParticleColor[] COLOR = new ParticleColor[]{
      new ParticleColor(0.1F, 0.1F), new ParticleColor(0.1F, 0.1F), new ParticleColor(0.12F, 0.12F)
   };

   public EntitySHShadowSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, COLOR, x, y, z, motionX, motionY, motionZ);
      this.particleScale = (float)(this.particleScale * 0.25);
      this.getDeltaMovement().x *= 0.25;
      this.getDeltaMovement().y *= 0.25;
      this.getDeltaMovement().z *= 0.25;
   }
}
