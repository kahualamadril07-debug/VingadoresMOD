package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;

public abstract class EntitySHSmokeFX extends EntitySHFX {
   public EntitySHSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.yd = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.zd = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.3F + 0.7F;
      this.quadSize = this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F;
      this.lifetime = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   @Override
   public void setSize(float width, float height) {
      double x = this.x;
      double y = this.y;
      double z = this.z;
      super.setSize(width, height);
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.yd += 0.004;
      this.move(this.xd, this.yd, this.zd);
      this.setSpriteFromAtlas(7 - this.age * 8 / this.lifetime);
      double d = 0.9;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }
}
