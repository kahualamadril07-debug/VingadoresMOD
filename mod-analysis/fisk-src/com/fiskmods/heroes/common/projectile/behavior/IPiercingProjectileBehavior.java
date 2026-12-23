package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.entity.EntityLivingBase;

public interface IPiercingProjectileBehavior {
   boolean canPierceDurability(SimulatedProjectile var1, EntityLivingBase var2);
}
