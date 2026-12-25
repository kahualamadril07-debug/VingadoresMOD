package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHThickSmokeFX extends EntitySHSmokeFX {
   public EntitySHThickSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.quadSize = this.random.nextFloat() * this.random.nextFloat() * 16.0F + 4.0F;
      this.lifetime = (int)(180.0 / (this.random.nextFloat() * 0.5 + 0.5)) + 2;
      this.rCol = this.gCol = this.bCol = this.random.nextFloat() * 0.3F + 0.2F;
      this.noClip = false; this.hasPhysics = !false;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.alpha = 1.0F;
      this.yd = this.yd + 0.002 / this.quadSize * this.random.nextFloat();
      this.move(this.xd, this.yd, this.zd);
      this.setSpriteFromAtlas(7 - this.age * 8 / this.lifetime);
      double d = 0.95;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
      this.quadSize = this.quadSize - this.quadSize / this.lifetime;
      if (this.onGround) {
         this.xd *= 0.7;
         this.zd *= 0.7;
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHThickSmokeFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
