package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class ProjectileTarget extends Vec3 {
   public final BlockPos blockPos;
   public final int sideHit;

   public ProjectileTarget(double x, double y, double z, BlockPos pos, int side) {
      super(x, y, z);
      this.blockPos = pos;
      this.sideHit = side;
   }

   public ProjectileTarget(Vec3 vec, BlockPos pos, int side) {
      this(vec.field_72450_a, vec.field_72448_b, vec.field_72449_c, pos, side);
   }

   public ProjectileTarget(MovingObjectPosition mop) {
      this(mop.field_72307_f, BlockPos.from(mop), mop.field_72310_e);
   }

   public boolean isBlock() {
      return this.blockPos != null;
   }
}
