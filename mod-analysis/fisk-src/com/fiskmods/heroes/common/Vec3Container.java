package com.fiskmods.heroes.common;

import java.util.function.DoubleSupplier;
import net.minecraft.entity.Entity;

public class Vec3Container {
   private final DoubleSupplier x;
   private final DoubleSupplier y;
   private final DoubleSupplier z;

   public Vec3Container(DoubleSupplier x, DoubleSupplier y, DoubleSupplier z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public double getX() {
      return this.x.getAsDouble();
   }

   public double getY() {
      return this.y.getAsDouble();
   }

   public double getZ() {
      return this.z.getAsDouble();
   }

   public static Vec3Container wrap(Entity entity) {
      return new Vec3Container(() -> entity.field_70165_t, () -> entity.field_70121_D.field_72338_b + entity.field_70131_O / 2.0F, () -> entity.field_70161_v);
   }
}
