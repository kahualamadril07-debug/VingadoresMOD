package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.particle.EntitySHBulletCasingFX;
import com.fiskmods.heroes.client.particle.EntitySHGunSmokeFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IProjectileWeapon;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.Random;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public enum BulletProjectileRenderer implements ProjectileRenderer {
   INSTANCE;

   BulletProjectileRenderer() {
   }

   @Override
   public void render(TrackingProjectile projectile, double viewX, double viewY, double viewZ, float partialTicks) {
      if (projectile.clientData != null) {
         Tessellator tessellator = Tessellator.instance;
         Vec3 tail = projectile.ray.getOffsetClientPosition(-projectile.ray.getTrailLength());
         Vec3 head = projectile.ray.getOffsetClientPosition(0.0);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         GL11.glDisable(2884);
         GL11.glDisable(3008);
         GL11.glShadeModel(7425);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         int sides = 6;
         double angle = 360.0F / sides;
         double l = tail.distanceTo(head);
         double w = 0.1;
         float fade = (float)projectile.getTrailFade();
         float[] afloat = (float[])projectile.clientData;
         GL11.glPushMatrix();
         GL11.glTranslated(head.xCoord - viewX, head.yCoord - viewY, head.zCoord - viewZ);
         SHRenderHelper.faceVec(head, tail);
         tessellator.startDrawing(6);

         for (int j = 0; j < sides; j++) {
            float rad = (float)Math.toRadians(angle * j);
            float rad1 = (float)Math.toRadians(angle * (j + 1));
            tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], 0.6F * fade);
            tessellator.addVertex(0.0, 0.0, 0.0);
            tessellator.setColorRGBA_F(afloat[0], afloat[1], afloat[2], 0.0F);
            tessellator.addVertex(Mth.sin(rad) * w, Mth.cos(rad) * w, l);
            tessellator.addVertex(Mth.sin(rad1) * w, Mth.cos(rad1) * w, l);
         }

         tessellator.draw();
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glEnable(3008);
         GL11.glEnable(2884);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }
   }

   @Override
   public void offset(
      TrackingProjectile projectile,
      LivingEntity entity,
      Matrix m,
      HumanoidModel biped,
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
         ItemStack stack = entity.getHeldItem();
         if (stack != null && stack.getItem() instanceof IProjectileWeapon) {
            Pair<BodyPart, Vec3> p = ((IProjectileWeapon)stack.getItem()).getProjectileOffset(projectile, entity, stack, isFirstPerson);
            Vec3 offsets = Vectors.multiply(p.getValue(), scale / 16.0F);
            BulletCasing casing = BulletCasing.IRON;
            BulletTip tip = BulletTip.IRON;
            if (stack.getItem() instanceof IGun) {
               Bullet bullet = IGun.getBulletType(stack);
               if (bullet != null) {
                  casing = bullet.getCasing();
                  tip = bullet.getTip();
               }
            }

            Vec3 v;
            if (isFirstPerson) {
               v = Vec3.createVectorHelper(offsets.xCoord, -offsets.yCoord, -offsets.zCoord);
               v.rotateAroundX(-((float)Math.toRadians(pitch)));
               v.rotateAroundY(-((float)Math.toRadians(yaw)));
               v.yCoord += 0.21F * scale;
               Vec3 v1 = Vec3.createVectorHelper(offsets.xCoord, -offsets.yCoord + 0.2F * scale, -offsets.zCoord - 0.2F * scale);
               v1.rotateAroundX(-((float)Math.toRadians(pitch)));
               v1.rotateAroundY(-((float)Math.toRadians(yaw)));
               v1.yCoord += 0.21F * scale;
               this.spawnCasing(entity, casing, Vectors.add(v1, pos), scale);
            } else {
               v = RenderPropParticles.orient(entity, biped, p.getKey(), offsets, m, yawOffset, scale, isClientPlayer).addVector(0.0, -yOffset, 0.0);
               Vec3 v1 = RenderPropParticles.orient(
                  entity, biped, p.getKey(), offsets.addVector(0.0, 0.0, -5.0F * scale / 16.0F), m, yawOffset, scale, isClientPlayer
               );
               this.spawnCasing(entity, casing, Vectors.add(v1, pos).addVector(0.0, -yOffset, 0.0), scale);
            }

            v = Vectors.add(v, pos);
            projectile.clientData = SHRenderHelper.hexToRGB(tip.getColor());
            projectile.ray.setClientOffset(v);
            Vec3 look = Vectors.multiply(entity.getLook(1.0F), 0.05F);
            EntityFX particle = new EntitySHGunSmokeFX(
               entity.worldObj, v.xCoord, v.yCoord, v.zCoord, look.xCoord, look.yCoord, look.zCoord
            );
            SHParticlesClient.spawnParticleClient(particle.multiplyVelocity(scale).multipleParticleScaleBy(scale));
         }
      }
   }

   public void spawnCasing(LivingEntity entity, BulletCasing casing, Vec3 v, float scale) {
      Random r = entity.worldObj.rand;
      double mx = r.nextDouble() * 2.0 - 1.0;
      double my = r.nextDouble();
      double mz = r.nextDouble() * 2.0 - 1.0;
      EntitySHBulletCasingFX particle = new EntitySHBulletCasingFX(
         entity, casing.getTextureLocation(), v.xCoord, v.yCoord, v.zCoord, mx, my, mz
      );
      particle.multiplyVelocity(scale).multipleParticleScaleBy(scale);
      Minecraft.getMinecraft().effectRenderer.addEffect(particle);
   }

   @Override
   public ProjectileRenderLayer getRenderLayer() {
      return ProjectileRenderLayers.SHADING;
   }
}
