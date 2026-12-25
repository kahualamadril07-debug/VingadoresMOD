package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.entity.Entity;

/** Port fiel de DamageSourceProjectile (1.7.10): fonte de dano de projétil simulado — campo original field_76382_s. */
public class DamageSourceProjectile extends EntityDamageSourceSH {
   public final SimulatedProjectile field_76382_s;

   public DamageSourceProjectile(String s, Entity entity, SimulatedProjectile projectile) {
      super(s, entity);
      this.field_76382_s = projectile;
   }
}
