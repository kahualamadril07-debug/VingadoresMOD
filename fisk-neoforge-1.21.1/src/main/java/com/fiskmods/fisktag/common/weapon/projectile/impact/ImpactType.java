package com.fiskmods.fisktag.common.weapon.projectile.impact;

import java.util.function.Supplier;

/** Port fiel de ImpactType (1.7.10). */
public enum ImpactType {
   NORMAL(ImpactNormal::new),
   LIGHTNING(ImpactLightning::new),
   EXPLOSION(ImpactExplosion::new),
   REFLECT(ImpactReflect::new),
   ARC(ImpactArc::new);

   public final Supplier<Impact> impact;

   ImpactType(Supplier<Impact> impact) {
      this.impact = impact;
   }
}
