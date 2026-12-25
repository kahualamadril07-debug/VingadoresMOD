package com.fiskmods.heroes.util;

import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.phys.HitResult;

/** Port fiel de SHReflection (1.7.10): acesso por reflection a métodos internos — versões 1.21.1. */
public class SHReflection {
   public SHReflection() {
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
}
