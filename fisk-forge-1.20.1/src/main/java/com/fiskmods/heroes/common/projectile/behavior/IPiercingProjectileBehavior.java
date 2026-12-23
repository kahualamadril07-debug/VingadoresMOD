package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.level.entity.LivingEntity;

public interface IPiercingProjectileBehavior {
   boolean canPierceDurability(SimulatedProjectile var1, LivingEntity var2);
}
