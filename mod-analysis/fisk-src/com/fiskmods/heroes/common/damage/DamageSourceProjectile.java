package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.entity.Entity;

public class DamageSourceProjectile extends EntityDamageSourceSH {
   public final SimulatedProjectile field_76382_s;

   public DamageSourceProjectile(String s, Entity entity, SimulatedProjectile projectile) {
      super(s, entity);
      this.field_76382_s = projectile;
   }
}
