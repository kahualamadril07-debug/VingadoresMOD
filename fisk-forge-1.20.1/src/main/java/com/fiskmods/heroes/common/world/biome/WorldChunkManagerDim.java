package com.fiskmods.heroes.common.world.biome;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import com.fiskmods.heroes.common.compat.BiomeGenBase;
import com.fiskmods.heroes.common.compat.WorldChunkManager;

public class WorldChunkManagerDim extends WorldChunkManager {
   private BiomeGenBase biomeGenerator;

   public WorldChunkManagerDim(BiomeGenBase biome) {
      this.biomeGenerator = biome;
   }

   public BiomeGenBase getBiomeGenAt(int x, int z) {
      return this.biomeGenerator;
   }

   public BiomeGenBase[] getBiomesForGeneration(BiomeGenBase[] biomes, int i, int i1, int x, int z) {
      if (biomes == null || biomes.length < x * z) {
         biomes = new BiomeGenBase[x * z];
      }

      Arrays.fill(biomes, 0, x * z, this.biomeGenerator);
      return biomes;
   }

   public float[] getRainfall(float[] rainfalls, int i, int i1, int x, int z) {
      if (rainfalls == null || rainfalls.length < x * z) {
         rainfalls = new float[x * z];
      }

      Arrays.fill(rainfalls, 0, x * z, 0.0F);
      return rainfalls;
   }

   public BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] biomes, int i, int i1, int x, int z) {
      if (biomes == null || biomes.length < x * z) {
         biomes = new BiomeGenBase[x * z];
      }

      Arrays.fill(biomes, 0, x * z, this.biomeGenerator);
      return biomes;
   }

   public BiomeGenBase[] getBiomeGenAt(BiomeGenBase[] biomes, int i, int i1, int x, int z, boolean b) {
      return this.loadBlockGeneratorData(biomes, i, i1, x, z);
   }

   public ChunkPosition findBiomePosition(int x, int y, int z, List list, Random random) {
      return list.contains(this.biomeGenerator) ? new ChunkPosition(x - z + random.nextInt(z * 2 + 1), 0, y - z + random.nextInt(z * 2 + 1)) : null;
   }

   public boolean areBiomesViable(int x, int y, int z, List list) {
      return list.contains(this.biomeGenerator);
   }
}
