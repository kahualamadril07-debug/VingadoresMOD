package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.registry.VillagerRegistry (1.7.10). */
import java.util.List;
import java.util.Random;

public class VillagerRegistry {
   public interface IVillageCreationHandler {
      Object getVillagePieceWeight(Random random, int i);
      Class getComponentClass();
      Object buildComponent(PieceWeight villagePiece, Start startPiece, List pieces, Random random, int p1, int p2, int p3, int p4, int p5);
   }

   public static void registerVillageCreationHandler(IVillageCreationHandler handler) { }
   public static void registerVillagerId(int id) { }

   // aliases para os tipos de peca (1.7.10 StructureVillagePieces.PieceWeight/Start)
   public static class PieceWeight {
      public Class weightClass;
      public int weight;
      public int placeLimit;
   }
   public static class Start extends StructureStart {
      public int getTerrainAverageHeight() { return 0; }
   }

   public interface IVillageTradeHandler {
      void manipulateTradesForVillager(Object villager, Object recipeList, Object random);
   }
}
