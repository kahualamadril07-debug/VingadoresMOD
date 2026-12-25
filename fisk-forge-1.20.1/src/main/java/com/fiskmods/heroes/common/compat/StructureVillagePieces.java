package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.world.gen.structure.StructureVillagePieces (1.7.10). */
import java.util.List;
import java.util.Random;

public class StructureVillagePieces {
   public static class PieceWeight {
      public Class weightClass;
      public int weight;
      public int placeLimit;
   }
   public static class Start extends StructureStart {
      public int getTerrainAverageHeight() { return 0; }
   }
   public static abstract class Village {
      public Object boundingBox;
   }
}
