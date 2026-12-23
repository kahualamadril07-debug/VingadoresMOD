package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.level.entity.Entity;

public class DamageSourceProjectile extends EntityDamageSourceSH {
   public final SimulatedProjectile projectile;

   public DamageSourceProjectile(String s, Entity entity, SimulatedProjectile projectile) {
      super(s, entity);
      this.projectile = projectile;
   }
}
