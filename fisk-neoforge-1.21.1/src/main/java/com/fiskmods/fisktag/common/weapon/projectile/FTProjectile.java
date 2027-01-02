package com.fiskmods.fisktag.common.weapon.projectile;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de FTProjectile (1.7.10). */
public interface FTProjectile {
   void shoot(LivingEntity var1, FiskTagWeapon var2, ProjectileEntry var3, Vec3 var4, Vec3 var5, float var6);

   default boolean handleEntityCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Entity entity,
      Vec3 hitVec,
      Vec3 direction,
      int sideHit
   ) {
      return true;
   }

   default void handleBlockCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Level world,
      ProjectileTarget target,
      Vec3 direction
   ) {
   }

   default boolean handleOtherCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Level world,
      Object obj,
      Vec3 hitVec,
      Vec3 direction,
      int sideHit
   ) {
      return true;
   }

   void read(JsonReader var1, String var2, JsonToken var3) throws IOException;
}
