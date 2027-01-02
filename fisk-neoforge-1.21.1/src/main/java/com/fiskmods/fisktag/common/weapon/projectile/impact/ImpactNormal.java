package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ImpactNormal (1.7.10).
 *  F9h: o ramo ShieldBarrier (dano a barreira de escudo) é religado fiel. */
public class ImpactNormal implements Impact {
   public ImpactNormal() {
   }

   @Override
   public boolean handleEntityCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Entity entity,
      Vec3 hitVec,
      Vec3 direction,
      int sideHit
   ) {
      Entity shooter = projectile.ray.getShooter();
      if (weapon.damage > 0) {
         FTHelper.damageEntity(entity, shooter, FTPlayerData.FTDamageType.WEAPON, weapon, weapon.calculateDamage(behavior), ModDamageSources.ENERGY);
      } else if (weapon.damageProfile != null) {
         weapon.damageProfile.apply(entity, shooter, ModDamageSources.ENERGY.apply(shooter), behavior.getCharge(), false);
      }

      return true;
   }

   @Override
   public boolean handleOtherCollision(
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
      if (weapon.damage > 0 && obj instanceof com.fiskmods.fisktag.common.game.ShieldBarrier) {
         net.minecraft.world.entity.Entity shooter = projectile.ray.getShooter();
         ((com.fiskmods.fisktag.common.game.ShieldBarrier)obj).damage(shooter, FTPlayerData.FTDamageType.WEAPON, weapon, weapon.calculateDamage(behavior));
      }

      return true;
   }

   @Override
   public void handleBlockCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Level world,
      ProjectileTarget target,
      Vec3 direction
   ) {
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      in.skipValue();
   }
}
