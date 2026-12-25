package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHFreezeRayFX extends EntitySHFX {
   private float flameScale;

   public EntitySHFreezeRayFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = this.xd * 0.01F + motionX;
      this.yd = this.yd * 0.01F + motionY;
      this.zd = this.zd * 0.01F + motionZ;
      this.flameScale = this.quadSize;
      this.rCol = 1.0F;
      this.gCol = 1.0F;
      this.bCol = 1.0F;
      this.lifetime = 3;
      this.noClip = false; this.hasPhysics = !false;
      this.setSpriteFromAtlas(7);
      this.xo = x;
      this.yo = y;
      this.zo = z;
      if (motionY == 0.0) {
         int divider = 10;
         EntitySHFreezeRayFX entity = new EntitySHFreezeRayFX(
            level,
            x + (this.random.nextDouble() - 0.5) / divider,
            y + (this.random.nextDouble() - 0.5) / divider,
            z + (this.random.nextDouble() - 0.5) / divider,
            motionX,
            1.0,
            motionZ,
            sprites
         );
         entity.rCol = 0.4F;
         entity.gCol = 0.70000005F;
         entity.bCol = 1.0F;
         entity.yd = 0.0;
         Minecraft.getInstance().particleEngine.add(entity);
      }
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f5 = (this.age + partialTicks) / this.lifetime;
      this.quadSize = this.flameScale * (1.0F - f5 * f5 * 0.5F) * 0.75F;
      super.render(buffer, camera, partialTicks);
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
         return new EntitySHFreezeRayFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
