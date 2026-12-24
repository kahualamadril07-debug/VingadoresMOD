package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.world.gen.structure.StructureBoundingBox (1.7.10). */
public class StructureBoundingBox {
   public int minX, minY, minZ, maxX, maxY, maxZ;
   public StructureBoundingBox() { }
   public StructureBoundingBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
      this.minX = minX; this.minY = minY; this.minZ = minZ; this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
   }
   public boolean intersectsWith(StructureBoundingBox other) { return false; }
   public void offset(int x, int y, int z) { }
   public boolean isVecInside(int x, int y, int z) { return false; }
}
