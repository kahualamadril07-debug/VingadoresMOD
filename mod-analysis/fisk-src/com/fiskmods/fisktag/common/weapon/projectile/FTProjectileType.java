package com.fiskmods.fisktag.common.weapon.projectile;

import java.util.function.Supplier;

public enum FTProjectileType {
   BEAM(FTProjectileBeam::new),
   GRENADE(FTProjectileGrenade::new);

   public final Supplier<FTProjectile> projectile;

   FTProjectileType(Supplier<FTProjectile> projectile) {
      this.projectile = projectile;
   }
}
