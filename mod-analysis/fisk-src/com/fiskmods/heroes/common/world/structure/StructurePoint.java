package com.fiskmods.heroes.common.world.structure;

import net.minecraft.util.ChunkCoordinates;

public class StructurePoint extends ChunkCoordinates {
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
      return this.field_71574_a == chunkcoordinates.field_71574_a && this.field_71573_c == chunkcoordinates.field_71573_c;
   }
}
