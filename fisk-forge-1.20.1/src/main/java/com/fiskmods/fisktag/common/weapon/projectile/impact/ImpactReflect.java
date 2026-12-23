package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.fisktag.common.weapon.projectile.FTProjectileBeamType;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.util.Vectors;
import com.google.common.base.Preconditions;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ImpactReflect extends ImpactNormal {
   private int maxBounces = 5;

   public ImpactReflect() {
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
      super.handleBlockCollision(projectile, weapon, e, behavior, world, target, direction);
      if (behavior.data == null) {
         behavior.data = 0;
      }

      if (!world.isClientSide && (Integer)behavior.data <= this.maxBounces) {
         if (world.getBlockState(target.blockPos.x, target.blockPos.y, target.blockPos.z) == FTBlocks.barrier) {
            return;
         }

         Preconditions.checkState(e.projectile instanceof FTProjectileBeamType, "Projectile type must be a beam!");
         Vec3 src = Vectors.copy(target);
         Vec3 dir = Vectors.copy(direction);
         ForgeDirection side = ForgeDirection.getOrientation(target.sideHit);
         float f = 0.01F;
         src.x = src.x + side.offsetX * f;
         src.y = src.y + side.offsetY * f;
         src.z = src.z + side.offsetZ * f;
         dir.x = dir.x * (Math.abs(side.offsetX) * 2 - 1);
         dir.y = dir.y * (Math.abs(side.offsetY) * 2 - 1);
         dir.z = dir.z * (Math.abs(side.offsetZ) * 2 - 1);
         behavior.data = (Integer)behavior.data + 1;
         ((FTProjectileBeamType)e.projectile).shoot(projectile.ray.getShooter(), weapon, e, src, dir, behavior);
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("maxBounces") && next == JsonToken.NUMBER) {
         this.maxBounces = (int)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }
}
