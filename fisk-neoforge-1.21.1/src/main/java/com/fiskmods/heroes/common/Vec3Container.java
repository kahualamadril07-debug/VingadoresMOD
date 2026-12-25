package com.fiskmods.heroes.common;

import java.util.function.DoubleSupplier;
import net.minecraft.world.entity.Entity;

/** Port fiel de Vec3Container (1.7.10): posição preguiçosa por fornecedores. */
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
      return new Vec3Container(() -> entity.getX(), () -> entity.getBoundingBox().minY + entity.getBbHeight() / 2.0F, () -> entity.getZ());
   }
}
