// Port fiel de StructureType (1.7.10) — tipos de estrutura geraveis (apenas NEXUS).
// NOTA: construct(World) e init(Configuration) pendentes do lote do sistema de estruturas
// (Structure/StructureNexus/StructureHelper/SHMapData); min/max ja nascem com os defaults.
package com.fiskmods.heroes.common.world.structure;

public enum StructureType {
   NEXUS("eternity_nexus", 48, 64, 8);

   public static final String[] NAMES = new String[values().length];
   public final String key;
   public final int defMinDistance;
   public final int defMaxDistance;
   public final int structureRadius;
   private int minDistance;
   private int maxDistance;

   StructureType(String s, int min, int max, int radius) {
      this.key = s;
      this.defMinDistance = min;
      this.defMaxDistance = max;
      this.structureRadius = radius;
      this.minDistance = min; // NOTA: init(Configuration) original pendente — defaults aplicados
      this.maxDistance = max;
   }

   public int getMinDistance() {
      return this.minDistance;
   }

   public int getMaxDistance() {
      return this.maxDistance;
   }

   public static StructureType get(String key) {
      for (StructureType type : values()) {
         if (key.equals(type.key)) {
            return type;
         }
      }

      return null;
   }

   static {
      for (int i = 0; i < NAMES.length; i++) {
         NAMES[i] = values()[i].key;
      }
   }
}
