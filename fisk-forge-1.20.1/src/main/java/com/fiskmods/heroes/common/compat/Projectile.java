package com.fiskmods.heroes.common.compat;

/** Interface fiel de Projectile usada pelo mod (1.7.10/Forge) — Projectile do vanilla 1.20.1 e classe. */
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface Projectile {
   Entity getOwner();
   void setOwner(Entity owner);
   Vec3 getPosition(float partialTicks);
   Vec3 getMotion();
   void setMotion(Vec3 motion);
}
