package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHEnergySmokeFX extends EntitySHFX {
   public EntitySHEnergySmokeFX(ClientLevel level, double x, double y, double z, double red, double green, double blue, SpriteSet sprites) {
      super(level, x, y, z, 0.0, 0.0, 0.0, sprites);
      this.xd = this.yd = this.zd = 0.0;
      this.quadSize = this.random.nextFloat() * this.random.nextFloat() * 1.0F + 1.0F;
      this.lifetime = (int)(16.0 / (this.random.nextFloat() * 0.3 + 0.7)) + 2;
      this.rCol = (float)red;
      this.gCol = (float)green;
      this.bCol = (float)blue;
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   @Override protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      this.alpha = 0.5F - (this.age + ClientRenderHandler.renderTick) / this.lifetime * 0.2F;
      super.render(buffer, camera, partialTicks);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.yd = this.yd + (0.014 - this.random.nextFloat() * 0.02);
      this.move(this.xd, this.yd, this.zd);
      this.setSpriteFromAtlas(7 - this.age * 8 / this.lifetime);
      double d = 0.9;
      this.xd *= d;
      this.yd *= d;
      this.zd *= d;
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
         return new EntitySHEnergySmokeFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
