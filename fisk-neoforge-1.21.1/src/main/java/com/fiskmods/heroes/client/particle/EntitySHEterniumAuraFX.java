package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.util.Mth;

public class EntitySHEterniumAuraFX extends EntitySHFX {
   private final double originX;
   private final double originY;
   private final double originZ;
   private final int direction;

   public EntitySHEterniumAuraFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.rCol = 0.5F + this.random.nextFloat() * 0.5F;
      this.gCol = this.random.nextFloat() * 0.4F;
      this.bCol = 0.9F + this.random.nextFloat() * 0.1F;
      this.originX = x;
      this.originY = y;
      this.originZ = z;
      this.setSpriteFromAtlas(0);
      this.setSize(0.02F, 0.02F);
      this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.5F);
      this.lifetime = (int)(20.0 / (Math.random() * 0.8 + 0.2));
      this.direction = this.random.nextInt(2) * 2 - 1;
      this.noClip = true; this.hasPhysics = !true;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      float f = (this.lifetime - this.age) / 8.0F * this.direction;
      float f1 = 0.75F;
      this.x = this.originX + Mth.cos(f) * f1;
      this.y = this.originY + Mth.sin(f * 100.0F) * f1 / 2.0F;
      this.z = this.originZ + Mth.sin(f) * f1;
      if (++this.age > this.lifetime) {
         this.remove();
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHEterniumAuraFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
