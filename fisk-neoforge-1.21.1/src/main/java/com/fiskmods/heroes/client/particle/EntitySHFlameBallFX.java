package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHFlameBallFX extends EntitySHFX {
   private float baseScale;

   public EntitySHFlameBallFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = this.xd * 0.01 + motionX;
      this.yd = this.yd * 0.01 + motionY;
      this.zd = this.zd * 0.01 + motionZ;
      this.quadSize = this.baseScale = 1.3F + this.random.nextFloat() * 0.5F;
      this.lifetime = (int)(3.0F / (this.random.nextFloat() * 0.8F + 0.2F)) + 4;
      this.noClip = false; this.hasPhysics = !false;
      this.setSpriteFromAtlas(18 + this.random.nextInt(2));
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f5 = (this.age + partialTicks) / this.lifetime;
      this.alpha = 1.0F - f5;
      this.quadSize = this.baseScale * (1.0F + f5 * f5 * 2.0F);
      this.bCol = 1.0F - f5 * f5;
      this.gCol = 1.0F - f5 * f5 * 0.6F;
      super.render(buffer, camera, partialTicks);
   }

   public EntitySHFlameBallFX multiplyScale(float scale) {
      this.baseScale *= scale;
      return this;
   }

   @Override protected int getLightColor(float partialTicks) {
      int i = super.getLightColor(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.alpha * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   @Override public float getQuadSize(float partialTicks) {
      return Math.min(this.alpha * 2.0F + super.getQuadSize(partialTicks), 1.0F);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.move(this.xd, this.yd, this.zd);
      this.xd *= 0.96;
      this.yd *= 0.96;
      this.zd *= 0.96;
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
         return new EntitySHFlameBallFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
