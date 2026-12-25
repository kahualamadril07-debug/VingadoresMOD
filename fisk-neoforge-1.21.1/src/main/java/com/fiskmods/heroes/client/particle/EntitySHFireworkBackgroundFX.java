package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de EntitySHFireworkBackgroundFX (1.7.10): clarão de fundo de fogos.
 * O quad manual do Tessellator original vira desenho no VertexConsumer do sheet,
 * com os UVs fixos do original.
 */
public class EntitySHFireworkBackgroundFX extends TextureSheetParticle {
   public EntitySHFireworkBackgroundFX(ClientLevel level, double x, double y, double z, double r, double g, double b) {
      super(level, x, y, z);
      this.lifetime = 6;
      this.quadSize = 3.0F;
      this.setColor((float) r, (float) g, (float) b); // fiel: func_70538_b
   }

   public EntitySHFireworkBackgroundFX(ClientLevel level, double x, double y, double z, double r, double g, double b, SpriteSet sprites) {
      this(level, x, y, z, r, g, b);
      if (sprites != null) {
         this.pickSprite(sprites);
      }
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float minU = 0.25F;
      float maxU = minU + 0.25F;
      float minV = 0.125F;
      float maxV = minV + 0.25F;
      float f10 = this.quadSize * Mth.sin((this.age + partialTicks - 1.0F) / this.lifetime * (float) Math.PI);
      this.alpha = 0.8F - (this.age + partialTicks - 1.0F) / this.lifetime;
      float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - camera.getPosition().x);
      float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - camera.getPosition().y);
      float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - camera.getPosition().z);
      Quaternionf rot = camera.rotation();
      Vector3f right = rot.transform(new Vector3f(1.0F, 0.0F, 0.0F));
      Vector3f up = rot.transform(new Vector3f(0.0F, 1.0F, 0.0F));
      int light = this.getLightColor(partialTicks);
      quad(buffer, x, y, z, right, up, -f10, -f10, minU, minV, light);
      quad(buffer, x, y, z, right, up, f10, -f10, maxU, minV, light);
      quad(buffer, x, y, z, right, up, f10, f10, maxU, maxV, light);
      quad(buffer, x, y, z, right, up, -f10, f10, minU, maxV, light);
   }

   private void quad(VertexConsumer buffer, float x, float y, float z, Vector3f right, Vector3f up, float rx, float ry, float u, float v, int light) {
      float vx = x + right.x * rx + up.x * ry;
      float vy = y + right.y * rx + up.y * ry;
      float vz = z + right.z * rx + up.z * ry;
      buffer.addVertex(vx, vy, vz).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHFireworkBackgroundFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }
}
