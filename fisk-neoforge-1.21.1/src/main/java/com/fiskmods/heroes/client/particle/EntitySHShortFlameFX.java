package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHShortFlameFX extends EntitySHFX {
   private float flameScale;

   public EntitySHShortFlameFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = this.xd * 0.01F + motionX;
      this.yd = this.yd * 0.01F + motionY;
      this.zd = this.zd * 0.01F + motionZ;
      double d6 = x + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      d6 = y + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      d6 = z + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      this.flameScale = this.quadSize;
      this.rCol = this.gCol = this.bCol = 1.0F;
      this.lifetime = (int)(2.0 / (Math.random() * 0.8 + 0.2)) + 2;
      this.noClip = false; this.hasPhysics = !false;
      this.setSpriteFromAtlas(48);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f6 = (this.age + partialTicks) / this.lifetime;
      this.quadSize = this.flameScale * (1.0F - f6 * f6 * 0.5F);
      super.render(buffer, camera, partialTicks);
   }

   public EntitySHShortFlameFX multiplyScale(float scale) {
      this.flameScale *= scale;
      return this;
   }

   @Override protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      }

      this.move(this.xd, this.yd, this.zd);
      this.xd *= 0.96F;
      this.yd *= 0.96F;
      this.zd *= 0.96F;
      if (this.onGround) {
         this.xd *= 0.7F;
         this.zd *= 0.7F;
      }
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHShortFlameFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
