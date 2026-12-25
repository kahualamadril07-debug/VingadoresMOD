package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de IPiercingProjectileBehavior (1.7.10): perfuração de durabilidade — original. */
public interface IPiercingProjectileBehavior {
   boolean canPierceDurability(SimulatedProjectile projectile, LivingEntity entity);
}
