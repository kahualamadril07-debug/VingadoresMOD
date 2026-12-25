package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHBlueFlameFX extends EntitySHFX {
   private float flameScale;

   public EntitySHBlueFlameFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = motionX;
      this.yd = motionY;
      this.zd = motionZ;
      this.flameScale = this.quadSize;
      this.rCol = this.gCol = this.bCol = 1.0F;
      this.lifetime = (int)(5.0 / (Math.random() * 0.25 + 0.75));
      this.noClip = false; this.hasPhysics = !false;
      this.setSpriteFromAtlas(0);
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f5 = (this.age + partialTicks) / this.lifetime;
      this.quadSize = this.flameScale * (1.0F - f5 * f5 * 0.5F);
      super.render(buffer, camera, partialTicks);
   }

   public EntitySHBlueFlameFX multiplyScale(float scale) {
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
         return new EntitySHBlueFlameFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
