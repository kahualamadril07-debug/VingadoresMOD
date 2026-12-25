package com.fiskmods.heroes.common.data.world;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

/** Port fiel integral de ShadowDome (1.7.10): esfera de sombra (luz reduzida). */
public class ShadowDome {
   public final double xCoord;
   public final double yCoord;
   public final double zCoord;
   public float radius;
   public float lightLevel;

   public ShadowDome(double x, double y, double z, float r, float light) {
      this.xCoord = x;
      this.yCoord = y;
      this.zCoord = z;
      this.radius = r;
      this.lightLevel = light;
   }

   public double centerDistanceSq(double x, double y, double z) {
      double d0 = x - this.xCoord;
      double d1 = y - this.yCoord;
      double d2 = z - this.zCoord;
      return d0 * d0 + d1 * d1 + d2 * d2;
   }

   public boolean contains(double x, double y, double z) {
      return this.centerDistanceSq(x, y, z) < this.radius * this.radius;
   }

   public boolean contains(Vec3 vec3) {
      return vec3.distanceToSqr(this.xCoord, this.yCoord, this.zCoord) < this.radius * this.radius;
   }

   public boolean intersects(ShadowDome dome) {
      return this.centerDistanceSq(dome.xCoord, dome.yCoord, dome.zCoord) < (this.radius + dome.radius) * (this.radius + dome.radius);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.radius, this.lightLevel, this.xCoord, this.yCoord, this.zCoord);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof ShadowDome)) {
         return false;
      }

      ShadowDome other = (ShadowDome)obj;
      return this.radius == other.radius
         && this.lightLevel == other.lightLevel
         && this.xCoord == other.xCoord
         && this.yCoord == other.yCoord
         && this.zCoord == other.zCoord;
   }
}
