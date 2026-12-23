package com.fiskmods.heroes.common.data.world;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

public class ShadowDome {
   public final double x;
   public final double y;
   public final double z;
   public float radius;
   public float lightLevel;

   public ShadowDome(double x, double y, double z, float r, float light) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = r;
      this.lightLevel = light;
   }

   public double centerDistanceSq(double x, double y, double z) {
      double d0 = x - this.x;
      double d1 = y - this.y;
      double d2 = z - this.z;
      return d0 * d0 + d1 * d1 + d2 * d2;
   }

   public boolean contains(double x, double y, double z) {
      return this.centerDistanceSq(x, y, z) < this.radius * this.radius;
   }

   public boolean contains(Vec3 vec3) {
      return vec3.distanceToSqr(this.x, this.y, this.z) < this.radius * this.radius;
   }

   public boolean intersects(ShadowDome dome) {
      return this.centerDistanceSq(dome.x, dome.y, dome.z) < (this.radius + dome.radius) * (this.radius + dome.radius);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.radius, this.lightLevel, this.x, this.y, this.z);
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
         && this.x == other.x
         && this.y == other.y
         && this.z == other.z;
   }
}
