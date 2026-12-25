package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHBulletSparkFX extends EntitySHFX {
   public EntitySHBulletSparkFX(ClientLevel level, double x, double y, double z, double motX, double motY, double motZ, SpriteSet sprites) {
      super(level, x, y, z, 0.0, 0.0, 0.0, sprites);
      this.xd = motX + (this.random.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.yd = motY + this.random.nextDouble() * 2.0 * 0.2F;
      this.zd = motZ + (this.random.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.rCol = 1.0F;
      this.gCol = 0.4F + this.random.nextFloat() * 0.2F;
      this.bCol = 0.2F;
      this.gravity = 2.0F;
      this.setSpriteFromAtlas(this.random.nextInt(2));
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.5F + 1.0F);
      this.lifetime = (int)(3.0F / (this.random.nextFloat() * 0.6F + 0.4F));
   }

   @Override protected int getLightColor(float partialTicks) {
      int i = super.getLightColor(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.rCol * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   @Override public float getQuadSize(float partialTicks) {
      return Math.min(this.rCol * 2.0F + super.getQuadSize(partialTicks), 1.0F);
   }

   public void tick() {
      super.tick();
      float t = 0.2F;
      this.rCol = this.rCol * (1.0F + (t / this.rCol - 1.0F) / 10.0F);
      this.gCol = this.gCol * (1.0F + (t / this.gCol - 1.0F) / 8.0F);
      this.bCol = this.bCol + (t - this.bCol) / 10.0F;
      if (this.spriteIndexU > 0 && this.random.nextFloat() < 0.2F) {
         this.spriteIndexU = 0;
      }

      float f1 = 0.97F;
      this.xd *= f1;
      this.yd *= f1;
      this.zd *= f1;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHBulletSparkFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
