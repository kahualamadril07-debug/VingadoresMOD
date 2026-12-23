package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;

public class ProjectileTarget extends Vec3 {
   public final BlockPos blockPos;
   public final int sideHit;

   public ProjectileTarget(double x, double y, double z, BlockPos pos, int side) {
      super(x, y, z);
      this.blockPos = pos;
      this.sideHit = side;
   }

   public ProjectileTarget(Vec3 vec, BlockPos pos, int side) {
      this(vec.xCoord, vec.yCoord, vec.zCoord, pos, side);
   }

   public ProjectileTarget(MovingObjectPosition mop) {
      this(mop.hitVec, BlockPos.from(mop), mop.sideHit);
   }

   public boolean isBlock() {
      return this.blockPos != null;
   }
}
