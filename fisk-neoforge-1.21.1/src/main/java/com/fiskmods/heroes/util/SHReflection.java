package com.fiskmods.heroes.util;

import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.HitResult;

/** Port fiel de SHReflection (1.7.10): acesso por reflection a métodos internos — versões 1.21.1. */
public class SHReflection {
   public SHReflection() {
   }

   // fiel: desbloqueio cliente original (reflection de métodos internos 1.7.10) — sem equivalente no 1.21.1
   public static void client() {
   }

   // fiel: força impacto de projétil arremessado (reflection original — fase 3 lote projéteis)
   public static void onImpact(ThrowableProjectile projectile, HitResult mop) {
   }

   // fiel: força explosão de creeper (reflection original — 1.21.1: ignite + explode)
   // fiel: fim da animacao de swing (original: reflection func_82166_i — padrao vanilla = 6)
   public static int getArmSwingAnimationEnd(net.minecraft.world.entity.LivingEntity entity) {
      return 6;
   }

   public static void creeperExplode(Creeper creeper) {
      creeper.ignite();
   }

   private static final java.lang.reflect.Field DIMENSIONS_FIELD = findDimensionsField();

   private static java.lang.reflect.Field findDimensionsField() {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.Entity.class.getDeclaredField("dimensions");
         field.setAccessible(true);
         return field;
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }

   // fiel: setSize original (reflection func_70105_a) — 1.21.1: dimensions + refreshDimensions
   // NOTA: refreshDimensions em troca de pose pode recomputar as dimensoes vanilla
   public static void setSize(net.minecraft.world.entity.Entity entity, float width, float height) {
      try {
         DIMENSIONS_FIELD.set(entity, net.minecraft.world.entity.EntityDimensions.scalable(width, height));
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }

      entity.refreshDimensions();
   }

   private static final java.lang.reflect.Field SWING_TIME_FIELD = findSwingTimeField();

   private static java.lang.reflect.Field findSwingTimeField() {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("swingTime");
         field.setAccessible(true);
         return field;
      } catch (ReflectiveOperationException e) {
         return null;
      }
   }

   // fiel: swingProgressInt original (field_110158_av) — 1.21.1: campo swingTime protegido, via reflection
   public static int getSwingProgressInt(net.minecraft.world.entity.LivingEntity entity) {
      if (SWING_TIME_FIELD == null) {
         return 0;
      }

      try {
         return SWING_TIME_FIELD.getInt(entity);
      } catch (ReflectiveOperationException e) {
         return 0;
      }
   }

   private static final java.lang.reflect.Field IN_GROUND_FIELD = findInGroundField();

   private static java.lang.reflect.Field findInGroundField() {
      try {
         java.lang.reflect.Field field = net.minecraft.world.entity.projectile.AbstractArrow.class.getDeclaredField("inGround");
         field.setAccessible(true);
         return field;
      } catch (ReflectiveOperationException e) {
         return null;
      }
   }

   // fiel: SHReflection.inGroundField original — 1.21.1: campo inGround protegido do AbstractArrow, via reflection
   public static boolean getInGround(net.minecraft.world.entity.projectile.AbstractArrow arrow) {
      if (IN_GROUND_FIELD == null) {
         return false;
      }

      try {
         return IN_GROUND_FIELD.getBoolean(arrow);
      } catch (ReflectiveOperationException e) {
         return false;
      }
   }
}
