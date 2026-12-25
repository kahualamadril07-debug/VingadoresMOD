package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Port fiel de EntitySHTelekinesisFX (1.7.10): partículas orbitando telecinese.
 * A Vec3 mutável do original vira Vector3f (mutável no JOML) com as mesmas rotações.
 */
public class EntitySHTelekinesisFX extends EntitySHFX {
   private final ParticleColors colors;
   private final Entity origin;
   private final Vector3f rotation;
   private final Vec3 direction;

   public EntitySHTelekinesisFX(ClientLevel level, Entity entity, ParticleColor[] color, Vec3 vec3, Vec3 vec31) {
      super(level, entity.getX(), entity.getY(), entity.getZ(), 0.0, 0.0, 0.0);
      this.origin = entity;
      this.rotation = new Vector3f((float) vec3.x, (float) vec3.y, (float) vec3.z);
      this.direction = vec31;
      this.colors = new ParticleColors(color, this.random);
      this.setSize(0.05F, 0.05F);
      this.quadSize = this.quadSize * (0.8F + this.random.nextFloat() * 0.2F);
      this.lifetime = (int) (6.0 / (Math.random() * 0.4 + 0.6));
      this.hasPhysics = false;
      this.tick();
      this.age--;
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
   public void render(com.mojang.blaze3d.vertex.VertexConsumer buffer, net.minecraft.client.Camera camera, float partialTicks) {
      this.alpha = 0.8F - (this.age + ClientRenderHandler.renderTick) / this.lifetime * 0.6F;
      super.render(buffer, camera, partialTicks);
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      float f5 = (this.age + ClientRenderHandler.renderTick) / 20.0F;
      double x = this.origin.getX();
      double y = this.origin.getBoundingBox().minY + this.origin.getBbHeight() / 2.0F;
      double z = this.origin.getZ();
      float f7 = 0.4F;
      this.rotation.rotateX((float) (this.direction.x * f7));
      this.rotation.rotateY((float) (this.direction.y * f7));
      this.rotation.rotateZ((float) (this.direction.z * f7));
      float f6 = 2.5F;
      x += this.rotation.x * this.origin.getBbWidth() / 2.0 * f6;
      y += this.rotation.y * this.origin.getBbHeight() / 2.0 * f6 * 0.6F;
      z += this.rotation.z * this.origin.getBbWidth() / 2.0 * f6;
      this.x = x;
      this.y = y;
      this.z = z;
      float f = (float) this.age / this.lifetime;
      f = FiskMath.curveCrests(f * 2.0F);
      this.rCol = this.colors.red(f);
      this.gCol = this.colors.green(f);
      this.bCol = this.colors.blue(f);
      this.setSpriteFromAtlas(7 - this.age * 8 / this.lifetime);
      if (++this.age > this.lifetime + 1) {
         this.remove();
      }
   }

}
