package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHFlightSmokeFX extends EntitySHSmokeFX {
   public EntitySHFlightSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = motionX;
      this.yd = motionY;
      this.zd = motionZ;
      this.lifetime = (int)(3.0 / (this.random.nextFloat() * 0.6 + 0.4));
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.2F + 0.2F;
      this.quadSize = 1.75F + this.random.nextFloat() * this.random.nextFloat() * 0.1F;
      this.noClip = false; this.hasPhysics = !false;
   }

   @Override
   public void tick() {
      super.tick();
      this.rCol = (float)(this.rCol + (0.4 - this.rCol) / this.lifetime);
      this.gCol = this.bCol = this.rCol;
   }

   public static class Small extends EntitySHFlightSmokeFX {
      public Small(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
         super(level, x, y, z, motionX, motionY, motionZ, sprites);
         this.quadSize /= 1.5F;
      }
   }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHFlightSmokeFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
   public static class SmallProvider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public SmallProvider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHFlightSmokeFX.Small(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
