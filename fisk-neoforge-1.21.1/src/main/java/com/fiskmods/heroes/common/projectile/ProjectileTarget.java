package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ProjectileTarget (1.7.10): alvo de um projétil (posição + bloco).
 * 1.21.1: Vec3 não pode ser estendido livremente — composição fiel com a mesma API usada pelo mod
 * (subtract/distanceTo).
 */
public class ProjectileTarget {
   public final double x;
   public final double y;
   public final double z;
   public final BlockPos blockPos;
   public final int sideHit;

   public ProjectileTarget(double x, double y, double z, BlockPos pos, int side) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.blockPos = pos;
      this.sideHit = side;
   }

   public ProjectileTarget(Vec3 vec, BlockPos pos, int side) {
      this(vec.x, vec.y, vec.z, pos, side);
   }

   // fiel: from(MovingObjectPosition) — hit em bloco preserva posição/lado
   public ProjectileTarget(HitResult mop) {
      this(mop.getLocation(), mop instanceof BlockHitResult ? BlockPos.of(((BlockHitResult)mop).getBlockPos()) : null,
         mop instanceof BlockHitResult ? ((BlockHitResult)mop).getDirection().ordinal() : 0);
   }

   public boolean isBlock() {
      return this.blockPos != null;
   }

   public Vec3 toVec3() {
      return new Vec3(this.x, this.y, this.z);
   }

   // fiel: func_72444_a — vetor do alvo menos o ponto dado
   public Vec3 subtract(Vec3 vec) {
      return new Vec3(this.x - vec.x, this.y - vec.y, this.z - vec.z);
   }

   // fiel: func_72438_d — distância entre o alvo e o ponto dado
   public double distanceTo(Vec3 vec) {
      double d0 = this.x - vec.x;
      double d1 = this.y - vec.y;
      double d2 = this.z - vec.z;
      return Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
   }

   public double distanceTo(ProjectileTarget other) {
      double d0 = this.x - other.x;
      double d1 = this.y - other.y;
      double d2 = this.z - other.z;
      return Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
   }
}
