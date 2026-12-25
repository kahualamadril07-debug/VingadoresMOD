package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de DamageSourceProjectile (1.7.10): fonte de dano de projétil simulado —
 * campo original (SimulatedProjectile) preservado. 1.21.1: DamageType virou datapack registry,
 * então o holder vem da fonte vanilla ARROW da entidade.
 */
public class DamageSourceProjectile extends DamageSource {
   public final SimulatedProjectile projectile;

   public DamageSourceProjectile(SimulatedProjectile projectile, Entity directEntity, Entity causingEntity) {
      super(arrowHolder(directEntity, causingEntity));
      this.projectile = projectile;
   }

   private static net.minecraft.core.Holder<net.minecraft.world.damagesource.DamageType> arrowHolder(Entity directEntity, Entity causingEntity) {
      Entity ref = directEntity != null ? directEntity : causingEntity;
      return ref != null
         ? ref.level().damageSources().arrow(null, null).typeHolder()
         : net.neoforged.neoforge.common.NeoForgeMod.ARROW_DAMAGE.value().builtInRegistryHolder();
   }

   public SimulatedProjectile getProjectile() {
      return this.projectile;
   }
}
