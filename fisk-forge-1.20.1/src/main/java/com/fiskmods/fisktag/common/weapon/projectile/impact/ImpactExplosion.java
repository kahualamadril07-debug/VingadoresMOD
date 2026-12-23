package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ImpactExplosion implements Impact {
   private float radius = 5.0F;
   private boolean affectsUser;

   public ImpactExplosion() {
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
      this.handle(projectile, entity.worldObj, hitVec, weapon, behavior);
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
      if (weapon.damage > 0 && obj instanceof ShieldBarrier) {
         Entity shooter = projectile.ray.getShooter();
         ((ShieldBarrier)obj).damage(shooter, FTPlayerData.FTDamageType.EXPLOSIVE_WEAPON, weapon, weapon.calculateDamage(behavior));
      }

      this.handle(projectile, world, hitVec, weapon, behavior);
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
      ForgeDirection side = ForgeDirection.getOrientation(target.sideHit);
      Vec3 pos = Vectors.copy(target);
      float f = 0.01F;
      pos.xCoord = pos.xCoord + side.offsetX * f;
      pos.yCoord = pos.yCoord + side.offsetY * f;
      pos.zCoord = pos.zCoord + side.offsetZ * f;
      this.handle(projectile, world, pos, weapon, behavior);
   }

   private void handle(SimulatedProjectile projectile, Level world, Vec3 pos, FiskTagWeapon weapon, ProjectileBehaviorFT behavior) {
      if (!world.isRemote) {
         DamageProfile profile = null;
         if (weapon.damage > 0) {
            profile = new DamageProfile(weapon.calculateDamage(behavior));
         } else {
            profile = weapon.damageProfile;
         }

         GrenadeExplosion.execute(
            world,
            projectile.ray.getShooter(),
            new GrenadeExplosion.GrenadeInfo(null, weapon),
            pos.xCoord,
            pos.yCoord,
            pos.zCoord,
            this.radius,
            profile,
            this.affectsUser
         );
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("radius") && next == JsonToken.NUMBER) {
         this.radius = (float)in.nextDouble();
      } else if (name.equals("affectsUser") && next == JsonToken.BOOLEAN) {
         this.affectsUser = in.nextBoolean();
      } else {
         in.skipValue();
      }
   }
}
