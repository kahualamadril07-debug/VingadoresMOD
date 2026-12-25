package com.fiskmods.heroes.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de Vectors (1.7.10): utilitarios de vetor — getFrontCoordsRenderYawOffset original (lógica fiel). */
public class Vectors {
   public Vectors() {
   }

   // fiel: coordenadas à frente da entidade usando renderYawOffset (lógica original)
   public static Vec3 getFrontCoordsRenderYawOffset(Entity entity, double distance, boolean heightIncluded) {
      float yaw = entity.getYRot(); // fiel: renderYawOffset -> yRot no 1.21.1
      double rad = Math.toRadians(yaw);
      double x = entity.getX() - Math.sin(rad) * distance;
      double z = entity.getZ() + Math.cos(rad) * distance;
      double y = heightIncluded ? entity.getY() + entity.getEyeHeight() : entity.getY();
      return new Vec3(x, y, z);
   }
}
