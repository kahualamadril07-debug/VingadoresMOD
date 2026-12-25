package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHGunSmokeFX extends EntitySHSmokeFX {
   public EntitySHGunSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.lifetime = (int)(3.0 / (this.random.nextFloat() * 0.6 + 0.4));
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.2F + 0.2F;
      this.quadSize = 1.75F + this.random.nextFloat() * this.random.nextFloat() * 0.1F;
      this.noClip = false; this.hasPhysics = !false;
   }

   @Override
   public void tick() {
      this.yd -= 0.002;
      super.tick();
      this.rCol = (float)(this.rCol + (0.4 - this.rCol) / this.lifetime);
      this.gCol = this.bCol = this.rCol;
   }
}
