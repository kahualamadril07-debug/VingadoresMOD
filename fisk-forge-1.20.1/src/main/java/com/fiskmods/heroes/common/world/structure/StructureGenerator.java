package com.fiskmods.heroes.common.world.structure;

import com.fiskmods.heroes.common.data.world.SHMapData;
import java.util.Random;
import net.minecraft.world.level.Level;

public class StructureGenerator {
   public StructureGenerator() {
   }

   public static void generateStructures(Level world, Random random, int chunkX, int chunkZ) {
      int x = (chunkX << 4) + 8;
      int z = (chunkZ << 4) + 8;

      for (StructureType type : StructureType.values()) {
         if (canStructureGenerateAtCoords(world, x, z, type)) {
            try {
               generateStructure(world, x, z, type, true);
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      }
   }

   public static void generateStructure(Level world, int x, int z, StructureType type, boolean natural) throws Exception {
      Random random = getRandomForCoords(world, x, z);
      Structure structure = type.construct(world);
      int y = structure.getYGen(random, x, z);
      structure.setCenter(x, y, z).generate(random);
      if (natural) {
         SHMapData.get(world).putStructureAt(world, x, y, z, type);
      }
   }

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

   public static Random getRandomForCoords(Level world, int x, int z) {
      return new Random(x * 341873128712L + z * 132897987541L + world.getSeed() + 235785655L);
   }
}
