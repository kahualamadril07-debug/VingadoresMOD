package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.mapper.Accessor;

/** Port fiel de JSCoords (1.7.10): accessor JS de coordenadas dimensionais. */
@Accessor
public class JSCoords {
   public static final JSCoords EMPTY = new JSCoords(new DimensionalCoords());
   final DimensionalCoords coords;

   private JSCoords(DimensionalCoords coords) {
      this.coords = coords;
   }

   public static JSCoords wrap(DimensionalCoords coords) {
      return coords != null ? new JSCoords(coords) : EMPTY;
   }

   @Accessor.Desc("Gets the x-component of these coordinates.")
   public int xCoord() {
      return this.coords.x;
   }

   @Accessor.Desc("Gets the y-component of these coordinates.")
   public int yCoord() {
      return this.coords.y;
   }

   @Accessor.Desc("Gets the z-component of these coordinates.")
   public int zCoord() {
      return this.coords.z;
   }

   @Accessor.Desc("Gets the dimension id of these coordinates.")
   public int dimension() {
      return this.coords.dimension;
   }

   @Accessor.Desc("Checks if these coordinates represent (0,0,0) in the Overworld dimension.")
   public boolean isZero() {
      return this.coords.isZero();
   }

   @Override
   public String toString() {
      return String.format("%s,%s,%s,%s", this.xCoord(), this.yCoord(), this.zCoord(), this.dimension());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj instanceof String && this.toString().equals(obj) ? true : this.toString().equals(String.valueOf(obj));
      }
   }
}
