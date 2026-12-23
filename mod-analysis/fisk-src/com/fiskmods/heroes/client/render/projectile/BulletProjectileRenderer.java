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
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public enum BulletProjectileRenderer implements ProjectileRenderer {
   INSTANCE;

   BulletProjectileRenderer() {
   }

   @Override
   public void render(TrackingProjectile projectile, double viewX, double viewY, double viewZ, float partialTicks) {
      if (projectile.clientData != null) {
         Tessellator tessellator = Tessellator.field_78398_a;
         Vec3 tail = projectile.ray.getOffsetClientPosition(-projectile.ray.getTrailLength());
         Vec3 head = projectile.ray.getOffsetClientPosition(0.0);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         GL11.glDisable(2884);
         GL11.glDisable(3008);
         GL11.glShadeModel(7425);
         OpenGlHelper.func_148821_a(770, 771, 1, 0);
         int sides = 6;
         double angle = 360.0F / sides;
         double l = tail.func_72438_d(head);
         double w = 0.1;
         float fade = (float)projectile.getTrailFade();
         float[] afloat = (float[])projectile.clientData;
         GL11.glPushMatrix();
         GL11.glTranslated(head.field_72450_a - viewX, head.field_72448_b - viewY, head.field_72449_c - viewZ);
         SHRenderHelper.faceVec(head, tail);
         tessellator.func_78371_b(6);

         for (int j = 0; j < sides; j++) {
            float rad = (float)Math.toRadians(angle * j);
            float rad1 = (float)Math.toRadians(angle * (j + 1));
            tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], 0.6F * fade);
            tessellator.func_78377_a(0.0, 0.0, 0.0);
            tessellator.func_78369_a(afloat[0], afloat[1], afloat[2], 0.0F);
            tessellator.func_78377_a(MathHelper.func_76126_a(rad) * w, MathHelper.func_76134_b(rad) * w, l);
            tessellator.func_78377_a(MathHelper.func_76126_a(rad1) * w, MathHelper.func_76134_b(rad1) * w, l);
         }

         tessellator.func_78381_a();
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
      EntityLivingBase entity,
      Matrix m,
      ModelBiped biped,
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
         ItemStack stack = entity.func_70694_bm();
         if (stack != null && stack.func_77973_b() instanceof IProjectileWeapon) {
            Pair<BodyPart, Vec3> p = ((IProjectileWeapon)stack.func_77973_b()).getProjectileOffset(projectile, entity, stack, isFirstPerson);
            Vec3 offsets = Vectors.multiply(p.getValue(), scale / 16.0F);
            BulletCasing casing = BulletCasing.IRON;
            BulletTip tip = BulletTip.IRON;
            if (stack.func_77973_b() instanceof IGun) {
               Bullet bullet = IGun.getBulletType(stack);
               if (bullet != null) {
                  casing = bullet.getCasing();
                  tip = bullet.getTip();
               }
            }

            Vec3 v;
            if (isFirstPerson) {
               v = Vec3.func_72443_a(offsets.field_72450_a, -offsets.field_72448_b, -offsets.field_72449_c);
               v.func_72440_a(-((float)Math.toRadians(pitch)));
               v.func_72442_b(-((float)Math.toRadians(yaw)));
               v.field_72448_b += 0.21F * scale;
               Vec3 v1 = Vec3.func_72443_a(offsets.field_72450_a, -offsets.field_72448_b + 0.2F * scale, -offsets.field_72449_c - 0.2F * scale);
               v1.func_72440_a(-((float)Math.toRadians(pitch)));
               v1.func_72442_b(-((float)Math.toRadians(yaw)));
               v1.field_72448_b += 0.21F * scale;
               this.spawnCasing(entity, casing, Vectors.add(v1, pos), scale);
            } else {
               v = RenderPropParticles.orient(entity, biped, p.getKey(), offsets, m, yawOffset, scale, isClientPlayer).func_72441_c(0.0, -yOffset, 0.0);
               Vec3 v1 = RenderPropParticles.orient(
                  entity, biped, p.getKey(), offsets.func_72441_c(0.0, 0.0, -5.0F * scale / 16.0F), m, yawOffset, scale, isClientPlayer
               );
               this.spawnCasing(entity, casing, Vectors.add(v1, pos).func_72441_c(0.0, -yOffset, 0.0), scale);
            }

            v = Vectors.add(v, pos);
            projectile.clientData = SHRenderHelper.hexToRGB(tip.getColor());
            projectile.ray.setClientOffset(v);
            Vec3 look = Vectors.multiply(entity.func_70676_i(1.0F), 0.05F);
            EntityFX particle = new EntitySHGunSmokeFX(
               entity.field_70170_p, v.field_72450_a, v.field_72448_b, v.field_72449_c, look.field_72450_a, look.field_72448_b, look.field_72449_c
            );
            SHParticlesClient.spawnParticleClient(particle.func_70543_e(scale).func_70541_f(scale));
         }
      }
   }

   public void spawnCasing(EntityLivingBase entity, BulletCasing casing, Vec3 v, float scale) {
      Random r = entity.field_70170_p.field_73012_v;
      double mx = r.nextDouble() * 2.0 - 1.0;
      double my = r.nextDouble();
      double mz = r.nextDouble() * 2.0 - 1.0;
      EntitySHBulletCasingFX particle = new EntitySHBulletCasingFX(
         entity, casing.getTextureLocation(), v.field_72450_a, v.field_72448_b, v.field_72449_c, mx, my, mz
      );
      particle.func_70543_e(scale).func_70541_f(scale);
      Minecraft.func_71410_x().field_71452_i.func_78873_a(particle);
   }

   @Override
   public ProjectileRenderLayer getRenderLayer() {
      return ProjectileRenderLayers.SHADING;
   }
}
