package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de DamageSourceProjectile (1.7.10): fonte de dano de projétil simulado —
 * campo original (SimulatedProjectile) preservado. 1.21.1: DamageType virou datapack registry,
 * então o holder vem da fonte vanilla ARROW da entidade (obrigatória em uso real: o projétil existe).
 */
public class DamageSourceProjectile extends DamageSource {
   public final SimulatedProjectile projectile;

   public DamageSourceProjectile(SimulatedProjectile projectile, Entity directEntity, Entity causingEntity) {
      super(arrowHolder(directEntity, causingEntity));
      this.projectile = projectile;
   }

   private static Holder<DamageType> arrowHolder(Entity directEntity, Entity causingEntity) {
      Entity ref = directEntity != null ? directEntity : causingEntity;
      return ref.level().damageSources().arrow(null, null).typeHolder();
   }

   public SimulatedProjectile getProjectile() {
      return this.projectile;
   }
}
