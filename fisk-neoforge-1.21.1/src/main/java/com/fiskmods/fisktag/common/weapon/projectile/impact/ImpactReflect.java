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
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ImpactReflect (1.7.10): ForgeDirection vira Direction.from3DDataValue (mesma ordem de ordinais); Vec3 mutavel vira reconstrucao. */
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
         if (world.getBlockState(target.blockPos.toMinecraft()).getBlock() == FTBlocks.barrier) {
            return;
         }

         Preconditions.checkState(e.projectile instanceof FTProjectileBeamType, "Projectile type must be a beam!");
         Vec3 src = Vectors.copy(target.toVec3());
         Vec3 dir = Vectors.copy(direction);
         Direction side = Direction.from3DDataValue(target.sideHit);
         float f = 0.01F;
         src = new Vec3(src.x + side.getStepX() * f, src.y + side.getStepY() * f, src.z + side.getStepZ() * f);
         dir = new Vec3(
            dir.x * (Math.abs(side.getStepX()) * 2 - 1),
            dir.y * (Math.abs(side.getStepY()) * 2 - 1),
            dir.z * (Math.abs(side.getStepZ()) * 2 - 1)
         );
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
