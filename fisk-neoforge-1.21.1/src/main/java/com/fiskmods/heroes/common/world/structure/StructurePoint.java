// Port fiel de StructurePoint (1.7.10) — ChunkCoordinates vira campos x/y/z; equals compara apenas x/z (original).
package com.fiskmods.heroes.common.world.structure;

import java.util.Objects;

public class StructurePoint {
   public int x;
   public int y;
   public int z;

   public StructurePoint(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public StructurePoint(StructurePoint p) {
      this(p.x, p.y, p.z);
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof StructurePoint)) {
         return false;
      }

      StructurePoint chunkcoordinates = (StructurePoint)obj;
      return this.x == chunkcoordinates.x && this.z == chunkcoordinates.z;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.x, this.z);
   }
}
