package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

/**
 * Port fiel de EntitySHDwarfStarEnergyFX (1.7.10): energia da estrela anã.
 * NOTA (1.21.1): o blend aditivo por camada (GL11 no meio do desenho) e o som de
 * explosão ocasional entram com o lote de render/som; o resto é fiel.
 */
public class EntitySHDwarfStarEnergyFX extends EntitySHFX {
   public EntitySHDwarfStarEnergyFX(ClientLevel level, double x, double y, double z, double motX, double motY, double motZ) {
      super(level, x, y, z, motX, motY, motZ);
      this.xd = motX;
      this.yd = motY;
      this.zd = motZ;
      float f = 0.7F + 0.3F * this.random.nextFloat();
      this.rCol = this.gCol = 0.4F * f;
      this.bCol = f;
      this.setSpriteFromAtlas(7);
      this.quadSize = this.quadSize * (1.5F + this.random.nextFloat() * 0.6F);
      this.lifetime = (int) (5.0 / (this.random.nextFloat() * 0.5F + 0.7F));
      this.gravity = 0.0F;
      this.noClip = false;
      this.hasPhysics = true;
   }

   public EntitySHDwarfStarEnergyFX(ClientLevel level, double x, double y, double z, double motX, double motY, double motZ, SpriteSet sprites) {
      this(level, x, y, z, motX, motY, motZ);
      if (sprites != null) {
         this.pickSprite(sprites);
      }
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f0 = this.quadSize;
      float f1 = this.alpha;
      float f = (this.age - 1 + partialTicks) / this.lifetime;
      this.quadSize *= 1.0F + 2.0F * f;
      this.alpha = Math.min(2.0F - 2.0F * f, 1.0F);
      super.render(buffer, camera, partialTicks);
      this.quadSize = f0;
      this.alpha = f1;
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   @Override
   public void tick() {
      this.setSpriteFromAtlas(7 - this.age * 7 / this.lifetime);
      this.alpha = this.alpha + (this.random.nextFloat() * 2.0F - 1.0F) / 20.0F;
      if (this.random.nextFloat() < 0.03F) {
         float f = 0.9F;
         float f1 = 0.15F;
         double mx = this.xd * f + (this.random.nextFloat() - 0.5F) * f1;
         double my = this.yd * f + (this.random.nextFloat() - 0.5F) * f1 - 0.2;
         double mz = this.zd * f + (this.random.nextFloat() - 0.5F) * f1;
         EntitySHDwarfStarEnergyFX particle = new EntitySHDwarfStarEnergyFX(this.level, this.x, this.y, this.z, mx, my, mz);
         particle.alpha = this.alpha * 0.6F;
         particle.quadSize = this.quadSize * 0.8F;
         SHParticlesClient.spawnParticleClient(particle);
      }

      // NOTA: som "explode" ocasional do original — lote sound

      float f = 0.75F;
      this.xd *= f;
      this.yd *= f;
      this.zd *= f;
      super.tick();
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHDwarfStarEnergyFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
