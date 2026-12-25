package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;

public class EntitySHShadowSmokeFX extends EntitySHCloudSmokeFX {
   private static final ParticleColor[] COLOR = new ParticleColor[]{
      new ParticleColor(0.1F, 0.1F), new ParticleColor(0.1F, 0.1F), new ParticleColor(0.12F, 0.12F)
   };

   public EntitySHShadowSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, COLOR, x, y, z, motionX, motionY, motionZ, sprites);
      this.quadSize = (float)(this.quadSize * 0.25);
      this.xd *= 0.25;
      this.yd *= 0.25;
      this.zd *= 0.25;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHShadowSmokeFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
