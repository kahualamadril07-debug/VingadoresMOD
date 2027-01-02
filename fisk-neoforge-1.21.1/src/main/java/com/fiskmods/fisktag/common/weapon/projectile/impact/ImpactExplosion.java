package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.world.sfx.GrenadeExplosion;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ImpactExplosion (1.7.10).
 *  NOTA (1.21.1): o ramo ShieldBarrier em handleOtherCollision adiado com o engine de partida. */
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
      this.handle(projectile, entity.level(), hitVec, weapon, behavior);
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
      // NOTA (1.21.1): dano a ShieldBarrier adiado com o engine de partida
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
      Direction side = Direction.from3DDataValue(target.sideHit);
      Vec3 pos = Vectors.copy(target.toVec3());
      float f = 0.01F;
      pos = new Vec3(pos.x + side.getStepX() * f, pos.y + side.getStepY() * f, pos.z + side.getStepZ() * f);
      this.handle(projectile, world, pos, weapon, behavior);
   }

   private void handle(SimulatedProjectile projectile, Level world, Vec3 pos, FiskTagWeapon weapon, ProjectileBehaviorFT behavior) {
      if (!world.isClientSide) {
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
            pos.x,
            pos.y,
            pos.z,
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
