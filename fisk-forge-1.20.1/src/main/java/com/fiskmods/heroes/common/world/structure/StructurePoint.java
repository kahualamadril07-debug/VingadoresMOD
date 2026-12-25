package com.fiskmods.heroes.common.world.structure;

import com.fiskmods.heroes.common.compat.ChunkPosition;

public class StructurePoint extends ChunkPosition {
   public StructurePoint(int x, int y, int z) {
      super(x, y, z);
   }

   public StructurePoint(StructurePoint p) {
      super(p);
   }

   public boolean equals(Object obj) {
      if (!(obj instanceof StructurePoint)) {
         return false;
      }

      StructurePoint chunkcoordinates = (StructurePoint)obj;
      return this.getX() == chunkcoordinates.getX() && this.getZ() == chunkcoordinates.getZ();
   }
}
