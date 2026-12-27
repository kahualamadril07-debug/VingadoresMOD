// Port parcial de StructureGenerator (1.7.10) — apenas a matematica de localizacao (integral).
// NOTA: generateStructure/generateStructures pendentes do lote do sistema de estruturas
// (Structure/StructureNexus/StructureHelper/SHMapData + hook de worldgen).
package com.fiskmods.heroes.common.world.structure;

import java.util.Random;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;

public class StructureGenerator {
   public StructureGenerator() {
   }

   // fiel: canStructureGenerateAtCoords original
   public static boolean canStructureGenerateAtCoords(Level world, int x, int z, StructureType type) {
      int xOriginal = x;
      int zOriginal = z;
      if (x < 0) {
         x -= type.getMaxDistance() - 1;
      }

      if (z < 0) {
         z -= type.getMaxDistance() - 1;
      }

      int x2 = x / type.getMaxDistance();
      int z2 = z / type.getMaxDistance();
      Random random = getRandomForCoords(world, x2, z2);
      x2 *= type.getMaxDistance();
      z2 *= type.getMaxDistance();
      x2 += random.nextInt(type.getMaxDistance() - type.getMinDistance());
      z2 += random.nextInt(type.getMaxDistance() - type.getMinDistance());
      return xOriginal == x2 && zOriginal == z2;
   }

   // fiel: getRandomForCoords original (world.func_72905_C() = getSeed — WorldGenLevel no 1.21.1)
   public static Random getRandomForCoords(Level world, int x, int z) {
      long seed = world instanceof WorldGenLevel wg ? wg.getSeed() : 0L;
      return new Random(x * 341873128712L + z * 132897987541L + seed + 235785655L);
   }
}
