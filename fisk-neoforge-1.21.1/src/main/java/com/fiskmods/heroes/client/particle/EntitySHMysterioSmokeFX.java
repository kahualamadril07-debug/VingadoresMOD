package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleParticleType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class EntitySHMysterioSmokeFX extends EntitySHTexturedFX {
   protected static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/particle/mysterio_smoke.png");
   private float baseScale;

   public EntitySHMysterioSmokeFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      super(level, x, y, z, motionX, motionY, motionZ, sprites);
      this.xd = this.xd * 0.01 + motionX;
      this.yd = this.yd * 0.01 + motionY;
      this.zd = this.zd * 0.01 + motionZ;
      this.quadSize = this.baseScale = 8.0F + this.random.nextFloat() * 3.0F;
      this.lifetime = (int)(18.0F / (this.random.nextFloat() * 0.2F + 0.8F)) + 4;
      this.noClip = false; this.hasPhysics = !false;
      this.xo = x;
      this.yo = y;
      this.zo = z;
      this.rCol = this.rCol - this.random.nextFloat() * 0.1F;
      this.bCol = this.gCol = this.rCol;
   }

   @Override
   public ResourceLocation getTexture() {
      return TEXTURE;
   }

   @Override public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      float f5 = (this.age + partialTicks) / this.lifetime;
      int i = Mth.floor(f5 * 12.0F);
      this.minU = i % 4 / 4.0F;
      this.maxU = this.minU + 0.26F;
      this.minV = i / 4 / 4.0F;
      this.maxV = this.minV + 0.25F;
      this.alpha = 1.0F - f5;
      this.quadSize = this.baseScale * (1.0F - f5 * f5 * 0.5F);
      super.render(buffer, camera, partialTicks);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.yd += 0.004F;
      this.move(this.xd, this.yd, this.zd);
      this.xd *= 0.96;
      this.yd *= 0.96;
      this.zd *= 0.96;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;

      public Provider(SpriteSet sprites) {
         this.sprites = sprites;
      }

      @Override
      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
         return new EntitySHMysterioSmokeFX(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
      }
   }
}
