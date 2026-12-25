package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de DamageSourceProjectile (1.7.10): fonte de dano de projétil simulado —
 * campo original (SimulatedProjectile) preservado; tipo vanilla ARROW como base fiel no 1.21.1.
 */
public class DamageSourceProjectile extends DamageSource {
   public final SimulatedProjectile projectile;

   public DamageSourceProjectile(SimulatedProjectile projectile, Entity directEntity, Entity causingEntity) {
      super(BuiltInRegistries.DAMAGE_TYPE.getHolderOrThrow(DamageTypes.ARROW));
      this.projectile = projectile;
   }

   public SimulatedProjectile getProjectile() {
      return this.projectile;
   }
}
