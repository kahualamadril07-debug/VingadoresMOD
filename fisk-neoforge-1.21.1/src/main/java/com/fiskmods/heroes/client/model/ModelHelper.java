// Port fiel do original 1.7.10 (Fase 6a, parcial) - rotacoes de voo/web-swing/cadaver.
package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Port parcial fiel de ModelHelper (1.7.10) — fase 6a.
 *
 * <p>NOTA (lote hero-render): o restante do original fica adiado — o cache
 * MODEL/getModel (props buscarem o modelo animado), renderBipedPre,
 * setRotationAnglesPre e as animacoes de swing/mira aplicadas ao
 * ModelBiped(1.7) — dependem do gancho de render do jogador no 1.21.1.
 * Entram aqui so os metodos de rotacao que o Mocap usa (rotateGliding,
 * rotateWebSwing, applyRotations) + rotateCorpse/getLimbSwing* fieis.
 * As interpolacoes prev/curr do 1.7 usam walkAnimation.speed() cru
 * (precedente do port: WingAnimation) por nao haver prevSpeed exposto.</p>
 */
public class ModelHelper {
   public ModelHelper() {
   }

   public static void rotateCorpse(Player player, float partialTicks) {
      Vec3 motion = SHClientUtils.getMotion(player);
      rotateGliding(player, motion, GLProxy.RENDER, partialTicks);
      int id = Vars.WEB_ROPE_ID.get(player);
      Entity rope;
      float timer;
      if (id > -1 && (timer = SHClientUtils.getWebSwingTimer(player)) > 0.0F && (rope = player.level().getEntity(id)) instanceof EntityWebRope) {
         // fiel: interpolate(double) 1.7 (curr, prev) -> overload (prev, current) do port
         double dx = SHRenderHelper.interpolate(rope.xo, rope.getX()) - SHRenderHelper.interpolate(player.xo, player.getX());
         double dy = SHRenderHelper.interpolate(rope.yo, rope.getY())
            + rope.getBbHeight() / 2.0F
            - SHRenderHelper.interpolate(player.yo, player.getY())
            - Vectors.getOffset(player);
         double dz = SHRenderHelper.interpolate(rope.zo, rope.getZ()) - SHRenderHelper.interpolate(player.zo, player.getZ());
         rotateWebSwing(player, motion, GLProxy.RENDER, dx, dy, dz, timer, partialTicks);
      }

      applyRotations(player, motion, GLProxy.RENDER, partialTicks);
   }

   public static void applyRotations(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         float limbSwingAmount = entity.walkAnimation.speed();
         float limbSwing = entity.walkAnimation.position() - entity.walkAnimation.speed() * (1.0F - partialTicks);
         float scale = gl != GLProxy.RENDER && iter != null ? Vars.SCALE.interpolate(entity, partialTicks) : 1.0F;
         HeroRenderer.get(iter, entity)
            .applyRotations(
               entity,
               motion,
               entity.getViewVector(partialTicks),
               gl,
               Vars.PLAYER_ANIMATION.get(entity),
               scale,
               limbSwing,
               limbSwingAmount,
               entity.tickCount + partialTicks,
               SHRenderHelper.interpolate(entity.yBodyRot, entity.yBodyRotO),
               SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO),
               SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO)
            );
      }
   }

   public static void rotateGliding(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      float f = Vars.GLIDING_TIMER.interpolate(entity, partialTicks);
      boolean flag = SHPredicates.GLIDING_FLIGHT2.test(entity, HeroTracker.iter(entity));
      if (f > 0.0F || flag) {
         f = FiskMath.curve(f);
         Vec3 look = entity.getViewVector(partialTicks);
         double vel = motion.x * motion.x + motion.z * motion.z;
         double dir = look.x * look.x + look.z * look.z;
         float f1 = 0.0F;
         float f2;
         if (flag && (f2 = Vars.WING_ANIMATION_TIMER.interpolate(entity, partialTicks)) > 0.0F) {
            f1 = Mth.clamp(FiskMath.curve((float)Math.min(Math.sqrt(vel) / 4.0F, 1.0F)), 0.0F, 1.0F) * f2;
         }

         gl.rotate((f - (1.0F - f) * f1 * 0.4F) * -(entity.getXRot() + 90.0F), 1.0, 0.0, 0.0);
         if (f > 0.0F && vel > 0.0 && dir > 0.0) {
            double d = (motion.x * look.x + motion.z * look.z) / Math.sqrt(vel * dir);
            double d1 = motion.x * look.z - motion.z * look.x;
            gl.rotate(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI, 0.0, 1.0, 0.0);
         }
      }
   }

   public static void rotateWebSwing(LivingEntity entity, Vec3 motion, GLProxy gl, double dx, double dy, double dz, float timer, float partialTicks) {
      double yaw = Math.toRadians(SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO));
      double l = motion.length();
      Vec3 v = Vectors.rotateAroundY(new Vec3(0.0, 0.0, 1.0), yaw);
      motion = Vectors.add(motion.normalize(), entity.getViewVector(partialTicks));
      motion = Vectors.interpolate(motion, v, Math.min(l, 1.0));
      double vert = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
      float yOffset = 1.62F * (gl == GLProxy.RENDER ? 1.0F : Vars.SCALE.interpolate(entity));
      timer = FiskMath.curve(timer);
      gl.translate(0.0, yOffset, 0.0);
      gl.rotate(Math.toDegrees(Math.atan2(motion.y, vert)) * timer, 1.0, 0.0, 0.0);
      gl.rotate(
         Vectors.rotateAroundY(Vectors.multiply(new Vec3(dx, 0.0, dz).normalize(), Math.sqrt(dx * dx + dy * dy + dz * dz)), yaw).x
            * Math.min(l, 1.0)
            * timer,
         0.0,
         0.0,
         1.0
      );
      gl.translate(0.0, -yOffset, 0.0);
   }

   public static float getLimbSwing(float limbSwing, LivingEntity entity) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (SpeedsterHelper.hasSuperSpeed(player) && (SpeedsterHelper.isOnTreadmill(player) || Vars.SPEEDING.get(player))) {
            float f = Math.max(SpeedsterHelper.getPlayerTopSpeed(player) / 40.0F, 1.0F);
            limbSwing *= Math.min(f, 5.0F);
         }
      }

      if (Vars.TENTACLE_LIFT.get(entity)) {
         limbSwing *= 0.35F;
      }

      return limbSwing;
   }

   public static float getLimbSwingAmount(float limbSwingAmount, LivingEntity entity) {
      float f = Vars.WING_ANIMATION_TIMER.interpolate(entity);
      if (f > 0.0F) {
         limbSwingAmount *= 1.0F - FiskMath.curve(f);
      }

      if (Vars.TENTACLE_LIFT.get(entity)) {
         limbSwingAmount *= 0.35F;
      }

      return limbSwingAmount;
   }
}
