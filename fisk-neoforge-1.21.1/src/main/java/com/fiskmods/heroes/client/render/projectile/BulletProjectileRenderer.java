package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.client.particle.EntitySHBulletCasingFX;
import com.fiskmods.heroes.client.particle.EntitySHGunSmokeFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de BulletProjectileRenderer (1.7.10): tracer cônico das balas.
 * O Tessellator imediato vira BufferBuilder POSITION_COLOR com a pose do estágio.
 * NOTA (lotes particle/prop/weapons): a orientação
 * de boca terceira-pessoa (RenderPropParticles) e o IProjectileWeapon (offset de
 * origem) entram nos seus lotes; aqui a origem é a posição do atirador.
 */
public enum BulletProjectileRenderer implements ProjectileRenderer {
   INSTANCE;

   BulletProjectileRenderer() {
   }

   @Override
   public void render(TrackingProjectile projectile, PoseStack pose, double viewX, double viewY, double viewZ, float partialTicks) {
      if (projectile.clientData != null) {
         Vec3 tail = projectile.ray.getOffsetClientPosition(-projectile.ray.getTrailLength());
         Vec3 head = projectile.ray.getOffsetClientPosition(0.0);
         int sides = 6;
         double angle = 360.0F / sides;
         double l = tail.distanceTo(head);
         double w = 0.1;
         float fade = (float) projectile.getTrailFade();
         float[] afloat = (float[]) projectile.clientData;

         pose.pushPose();
         pose.translate(head.x - viewX, head.y - viewY, head.z - viewZ);
         // fiel: faceVec(head, tail) — +Z local aponta da cabeça para a cauda
         Vector3f dir = new Vector3f((float) (tail.x - head.x), (float) (tail.y - head.y), (float) (tail.z - head.z));
         if (dir.lengthSquared() > 0.0F) {
            pose.mulPose(new Quaternionf().rotateTo(new Vector3f(0.0F, 0.0F, 1.0F), dir.normalize()));
         }

         Matrix4f matrix = pose.last().pose();
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

         for (int j = 0; j < sides; j++) {
            float rad = (float) Math.toRadians(angle * j);
            float rad1 = (float) Math.toRadians(angle * (j + 1));
            vertex(buffer, matrix, 0.0F, 0.0F, 0.0F, afloat[0], afloat[1], afloat[2], 0.6F * fade);
            vertex(buffer, matrix, Mth.sin(rad) * (float) w, Mth.cos(rad) * (float) w, (float) l, afloat[0], afloat[1], afloat[2], 0.0F);
            vertex(buffer, matrix, Mth.sin(rad1) * (float) w, Mth.cos(rad1) * (float) w, (float) l, afloat[0], afloat[1], afloat[2], 0.0F);
         }

         BufferUploader.drawWithShader(buffer.build());
         pose.popPose();
      }
   }

   private static void vertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
      float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
      float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
      float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
      buffer.addVertex(nx, ny, nz).setColor(r, g, b, a);
   }

   @Override
   public void offset(
      TrackingProjectile projectile,
      LivingEntity entity,
      HumanoidModel<?> biped,
      Vec3 pos,
      double yOffset,
      float yaw,
      float yawOffset,
      float pitch,
      float scale,
      boolean isFirstPerson,
      boolean isClientPlayer
   ) {
      if (projectile.getRenderType() != ProjectileRenderType.BULLET_SUIT) {
         ItemStack stack = entity.getMainHandItem();
         if (!stack.isEmpty() && stack.getItem() instanceof IGun) {
            BulletCasing casing = BulletCasing.IRON;
            BulletTip tip = BulletTip.IRON;
            Bullet bullet = IGun.getBulletType(stack);
            if (bullet != null) {
               casing = bullet.getCasing();
               tip = bullet.getTip();
            }

            // NOTA: origem refinada pelo IProjectileWeapon.getProjectileOffset (lote weapons);
            // o spawn do casing é fiel, a origem aqui é a posição do projétil:
            if (entity.level() instanceof ClientLevel clientLevel) {
               this.spawnCasing(entity, casing, pos, scale);
               Vec3 look = entity.getViewVector(1.0F).scale(0.05F);
               EntitySHGunSmokeFX smoke = new EntitySHGunSmokeFX(clientLevel, pos.x, pos.y, pos.z, look.x, look.y, look.z, null);
               smoke.setScale(scale);
               SHParticlesClient.spawnParticleClient(smoke);
            }

            projectile.clientData = SHRenderHelper.hexToRGB(tip.getColor());
            projectile.ray.setClientOffset(pos);
         }
      }
   }

   // fiel: spawnCasing do original (velocidade aleatória de ejeção da cápsula)
   public void spawnCasing(LivingEntity entity, BulletCasing casing, Vec3 v, float scale) {
      if (entity.level() instanceof ClientLevel clientLevel) {
         net.minecraft.util.RandomSource r = clientLevel.random;
         double mx = r.nextDouble() * 2.0 - 1.0;
         double my = r.nextDouble();
         double mz = r.nextDouble() * 2.0 - 1.0;
         EntitySHBulletCasingFX particle = new EntitySHBulletCasingFX(
            clientLevel, entity, casing.getTextureLocation(), v.x, v.y, v.z, mx, my, mz
         );
         particle.setScale(scale);
         SHParticlesClient.spawnParticleClient(particle);
      }
   }

   @Override
   public ProjectileRenderLayer getRenderLayer() {
      return ProjectileRenderLayers.SHADING;
   }
}
