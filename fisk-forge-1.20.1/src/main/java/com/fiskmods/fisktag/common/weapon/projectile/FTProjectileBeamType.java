package com.fiskmods.fisktag.common.weapon.projectile;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.phys.Vec3;

public interface FTProjectileBeamType {
   void shoot(Entity var1, FiskTagWeapon var2, ProjectileEntry var3, Vec3 var4, Vec3 var5, ProjectileBehaviorFT var6);
}
