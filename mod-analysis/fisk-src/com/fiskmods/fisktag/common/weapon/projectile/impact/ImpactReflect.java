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
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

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
      World world,
      ProjectileTarget target,
      Vec3 direction
   ) {
      super.handleBlockCollision(projectile, weapon, e, behavior, world, target, direction);
      if (behavior.data == null) {
         behavior.data = 0;
      }

      if (!world.field_72995_K && (Integer)behavior.data <= this.maxBounces) {
         if (world.func_147439_a(target.blockPos.x, target.blockPos.y, target.blockPos.z) == FTBlocks.barrier) {
            return;
         }

         Preconditions.checkState(e.projectile instanceof FTProjectileBeamType, "Projectile type must be a beam!");
         Vec3 src = Vectors.copy(target);
         Vec3 dir = Vectors.copy(direction);
         ForgeDirection side = ForgeDirection.getOrientation(target.sideHit);
         float f = 0.01F;
         src.field_72450_a = src.field_72450_a + side.offsetX * f;
         src.field_72448_b = src.field_72448_b + side.offsetY * f;
         src.field_72449_c = src.field_72449_c + side.offsetZ * f;
         dir.field_72450_a = dir.field_72450_a * (Math.abs(side.offsetX) * 2 - 1);
         dir.field_72448_b = dir.field_72448_b * (Math.abs(side.offsetY) * 2 - 1);
         dir.field_72449_c = dir.field_72449_c * (Math.abs(side.offsetZ) * 2 - 1);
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
