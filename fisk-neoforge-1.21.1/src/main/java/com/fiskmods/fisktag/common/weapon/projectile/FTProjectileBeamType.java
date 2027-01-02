package com.fiskmods.fisktag.common.weapon.projectile;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de FTProjectileBeamType (1.7.10). */
public interface FTProjectileBeamType {
   void shoot(Entity var1, FiskTagWeapon var2, ProjectileEntry var3, Vec3 var4, Vec3 var5, ProjectileBehaviorFT var6);
}
