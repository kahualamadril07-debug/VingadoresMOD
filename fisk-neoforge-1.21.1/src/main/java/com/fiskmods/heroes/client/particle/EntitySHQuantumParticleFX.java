package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHQuantumParticleFX extends EntitySHFX {
   public EntitySHQuantumParticleFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = this.xd * 0.01 + motionX;
      this.yd = this.yd * 0.01 + motionY;
      this.zd = this.zd * 0.01 + motionZ;
      this.rCol = 0.2F + this.random.nextFloat() * 0.6F;
      this.gCol = 0.7F;
      this.bCol = 0.3F;
      this.quadSize = (this.random.nextFloat() * 0.2F + 0.8F) * 4.0F;
      this.lifetime = (int)(20.0F / (this.random.nextFloat() * 0.9F + 0.1F));
      this.alpha = 0.5F;
      this.noClip = true; this.hasPhysics = !true;
      this.setSpriteFromAtlas(this.random.nextInt(2));
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      this.alpha = 0.8F * FiskMath.animate(this.age + partialTicks, this.lifetime, 0.0F, 4.0F, 4.0F);
      super.render(buffer, camera, partialTicks);
   }

   @Override protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHQuantumParticleFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
