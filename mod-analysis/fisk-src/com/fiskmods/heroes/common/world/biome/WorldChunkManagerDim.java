package com.fiskmods.heroes.common.world.biome;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;

public class WorldChunkManagerDim extends WorldChunkManager {
   private BiomeGenBase biomeGenerator;

   public WorldChunkManagerDim(BiomeGenBase biome) {
      this.biomeGenerator = biome;
   }

   public BiomeGenBase func_76935_a(int x, int z) {
      return this.biomeGenerator;
   }

   public BiomeGenBase[] func_76937_a(BiomeGenBase[] biomes, int i, int i1, int x, int z) {
      if (biomes == null || biomes.length < x * z) {
         biomes = new BiomeGenBase[x * z];
      }

      Arrays.fill(biomes, 0, x * z, this.biomeGenerator);
      return biomes;
   }

   public float[] func_76936_a(float[] rainfalls, int i, int i1, int x, int z) {
      if (rainfalls == null || rainfalls.length < x * z) {
         rainfalls = new float[x * z];
      }

      Arrays.fill(rainfalls, 0, x * z, 0.0F);
      return rainfalls;
   }

   public BiomeGenBase[] func_76933_b(BiomeGenBase[] biomes, int i, int i1, int x, int z) {
      if (biomes == null || biomes.length < x * z) {
         biomes = new BiomeGenBase[x * z];
      }

      Arrays.fill(biomes, 0, x * z, this.biomeGenerator);
      return biomes;
   }

   public BiomeGenBase[] func_76931_a(BiomeGenBase[] biomes, int i, int i1, int x, int z, boolean b) {
      return this.func_76933_b(biomes, i, i1, x, z);
   }

   public ChunkPosition func_150795_a(int x, int y, int z, List list, Random rand) {
      return list.contains(this.biomeGenerator) ? new ChunkPosition(x - z + rand.nextInt(z * 2 + 1), 0, y - z + rand.nextInt(z * 2 + 1)) : null;
   }

   public boolean func_76940_a(int x, int y, int z, List list) {
      return list.contains(this.biomeGenerator);
   }
}
