package com.fiskmods.heroes.common.world.structure;

import net.minecraft.util.ChunkPos;

public class StructurePoint extends ChunkPos {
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
      return this.posX == chunkcoordinates.posX && this.posZ == chunkcoordinates.posZ;
   }
}
