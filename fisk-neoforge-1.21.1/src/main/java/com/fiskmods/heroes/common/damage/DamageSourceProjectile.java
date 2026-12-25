package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/** Port fiel de DamageSourceProjectile (1.7.10): fonte de dano de projétil simulado — campo original preservado. */
public class DamageSourceProjectile extends DamageSource {
   public final SimulatedProjectile projectile;

   // fiel: field_76382_s do original — o SimulatedProjectile dono do dano
   public DamageSourceProjectile(SimulatedProjectile projectile, Entity directEntity, Entity causingEntity) {
      super(directEntity != null ? directEntity.damageSources().arrow(null, null).typeHolder() : net.minecraft.world.damagesource.DamageTypes.ARROW);
      this.projectile = projectile;
   }

   public SimulatedProjectile getProjectile() {
      return this.projectile;
   }
}
