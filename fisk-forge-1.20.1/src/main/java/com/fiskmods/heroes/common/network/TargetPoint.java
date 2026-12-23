package com.fiskmods.heroes.common.network;

/**
 * Port fiel de NetworkRegistry.TargetPoint (1.7.10).
 * Mesma assinatura: (dimensao, x, y, z, alcance).
 */
public class TargetPoint {
   public final int dimension;
   public final double x;
   public final double y;
   public final double z;
   public final double range;

   public TargetPoint(int dimension, double x, double y, double z, double range) {
      this.dimension = dimension;
      this.x = x;
      this.y = y;
      this.z = z;
      this.range = range;
   }
}
