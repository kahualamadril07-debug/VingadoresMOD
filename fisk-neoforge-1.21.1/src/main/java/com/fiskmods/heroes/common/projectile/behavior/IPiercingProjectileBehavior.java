package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.entity.Entity;

/** Port fiel de IPiercingProjectileBehavior (1.7.10): perfuração de durabilidade — assinatura original preservada. */
public interface IPiercingProjectileBehavior extends IProjectileBehavior {
   boolean canPierceDurability(SimulatedProjectile projectile, Entity entity);
}
