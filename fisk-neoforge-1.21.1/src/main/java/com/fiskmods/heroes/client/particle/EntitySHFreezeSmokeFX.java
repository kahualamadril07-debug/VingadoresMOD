package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHFreezeSmokeFX extends EntitySHSmokeFX {
   public EntitySHFreezeSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.quadSize = this.random.nextFloat() * this.random.nextFloat() * 16.0F + 1.0F;
      this.lifetime = (int)(8.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
      this.rCol = this.random.nextFloat() * 0.3F + 0.7F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.noClip = false; this.hasPhysics = !false;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHFreezeSmokeFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
