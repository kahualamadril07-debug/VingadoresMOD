package com.fiskmods.heroes.common.world.structure;

import com.fiskmods.heroes.common.DimensionalCoords;
import java.util.Objects;

public class StructureLocation {
   public final StructureType type;
   public final DimensionalCoords coords;

   public StructureLocation(StructureType type, DimensionalCoords coords) {
      this.type = type;
      this.coords = coords;
   }

   public boolean isInRangeTo(int x, int y, int z, int dimension) {
      return dimension == this.coords.dimension && this.coords.getDistanceSquared(x, y, z) < this.type.structureRadius * this.type.structureRadius;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.coords, this.type);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof StructureLocation)) {
         return false;
      }

      StructureLocation other = (StructureLocation)obj;
      return Objects.equals(this.coords, other.coords) && this.type == other.type;
   }
}
