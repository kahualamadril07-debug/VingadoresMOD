package com.fiskmods.heroes.common.world.structure;

import com.fiskmods.heroes.common.DimensionalCoords;
import java.util.Objects;

// fiel: StructureLocation original (1.7.10) integral — tipo + coordenadas dimensionais de uma estrutura registrada
public class StructureLocation {
   public final StructureType type;
   public final DimensionalCoords coords;

   public StructureLocation(StructureType type, DimensionalCoords coords) {
      this.type = type;
      this.coords = coords;
   }

   // fiel: func_71569_e (distancia²) < structureRadius² na mesma dimensao
   public boolean isInRangeTo(int x, int y, int z, int dimension) {
      int dx = x - this.coords.x;
      int dy = y - this.coords.y;
      int dz = z - this.coords.z;
      return dimension == this.coords.dimension && dx * dx + dy * dy + dz * dz < this.type.structureRadius * this.type.structureRadius;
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
