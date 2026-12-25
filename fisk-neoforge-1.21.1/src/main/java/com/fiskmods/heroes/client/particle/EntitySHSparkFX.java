package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHSparkFX extends EntitySHFX {
   public EntitySHSparkFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, 0.0, 0.0, 0.0, sprites);
      this.xd = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.yd = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.zd = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.rCol = 1.0F;
      this.gCol = 0.1F + this.random.nextFloat() * 0.5F;
      this.bCol = 0.0F;
      this.setSpriteFromAtlas(this.random.nextInt(3));
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.5F + 1.0F);
   }

   @Override protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   public void tick() {
      super.tick();
      this.yd -= 0.05;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHSparkFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
