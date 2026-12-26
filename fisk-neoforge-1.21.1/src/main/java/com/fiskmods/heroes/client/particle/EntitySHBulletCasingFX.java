package com.fiskmods.heroes.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de EntitySHBulletCasingFX (1.7.10): capsula de bala ejetada.
 * NOTA (1.21.1): o renderType 3 custom desenhando ModelBulletCasing 3D
 * (0.0625F) entra com o lote particles-3D; aqui o quad billboard carrega
 * as rotacoes yaw/pitch fieis e a textura do casing (tamanho da caixa
 * 1x1x2 a 0.0625F). O glow de setLighting vira fullbright do sheet.
 */
public class EntitySHBulletCasingFX extends EntitySHTexturedFX {
   private final ResourceLocation textureLocation;
   private float prevYaw;
   private float curYaw;
   private float prevPitch;
   private float curPitch;
   private float rotYaw;
   private float rotPitch;

   public EntitySHBulletCasingFX(ClientLevel level, Entity entity, ResourceLocation location, double x, double y, double z, double vx, double vy, double vz) {
      super(level, x, y, z, vx, vy, vz, null);
      this.prevYaw = this.curYaw = entity.getYRot();
      this.prevPitch = this.curPitch = entity.getXRot();
      double max = Math.max(Math.abs(this.curYaw), Math.abs(this.curPitch));
      if (max != 0.0) {
         this.rotYaw = (float)(this.curYaw / max);
         this.rotPitch = (float)(this.curPitch / max);
      }
      this.setScale(0.75F);
      this.lifetime = 40;
      this.gravity = 2.0F;
      this.textureLocation = location;
   }

   @Override
   public ResourceLocation getTexture() {
      return this.textureLocation;
   }

   @Override
   public void tick() {
      this.prevYaw = this.curYaw;
      this.prevPitch = this.curPitch;

      if (this.onGround) {
         this.xd *= 0.6;
         this.zd *= 0.6;
      } else {
         this.curYaw += this.rotYaw * 40.0F;
         this.curPitch += this.rotPitch * 40.0F;
         this.xd *= 0.9;
         this.yd *= 0.9;
         this.zd *= 0.9;
      }

      super.tick();
   }

   @Override
   public void render(VertexConsumer consumer, Camera camera, float partialTicks) {
      float yaw = this.prevYaw + (this.curYaw - this.prevYaw) * partialTicks;
      float pitch = this.prevPitch + (this.curPitch - this.prevPitch) * partialTicks;

      Quaternionf quaternion = new Quaternionf(camera.rotation());
      quaternion.mul(new Quaternionf().rotateY((float)Math.toRadians(-yaw)));
      quaternion.mul(new Quaternionf().rotateZ((float)Math.toRadians(pitch)));

      float x = (float)(this.xo + (this.x - this.xo) * partialTicks) - 0.0F;
      float y = (float)(this.yo + (this.y - this.yo) * partialTicks) - 0.005F;
      float z = (float)(this.zo + (this.z - this.zo) * partialTicks);
      float size = this.quadSize * 0.125F;
      int light = this.getLightColor(partialTicks);

      Matrix4f matrix = new Matrix4f();
      Vector3f v1 = new Vector3f(-1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size);
      Vector3f v2 = new Vector3f(1.0F, -1.0F, 0.0F).rotate(quaternion).mul(size);
      Vector3f v3 = new Vector3f(1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size);
      Vector3f v4 = new Vector3f(-1.0F, 1.0F, 0.0F).rotate(quaternion).mul(size);

      consumer.addVertex(matrix, x + v1.x, y + v1.y, z + v1.z).setColor(255, 255, 255, 255).setUv(0.0F, 1.0F).setLight(light);
      consumer.addVertex(matrix, x + v2.x, y + v2.y, z + v2.z).setColor(255, 255, 255, 255).setUv(1.0F, 1.0F).setLight(light);
      consumer.addVertex(matrix, x + v3.x, y + v3.y, z + v3.z).setColor(255, 255, 255, 255).setUv(1.0F, 0.0F).setLight(light);
      consumer.addVertex(matrix, x + v4.x, y + v4.y, z + v4.z).setColor(255, 255, 255, 255).setUv(0.0F, 0.0F).setLight(light);
   }
}
