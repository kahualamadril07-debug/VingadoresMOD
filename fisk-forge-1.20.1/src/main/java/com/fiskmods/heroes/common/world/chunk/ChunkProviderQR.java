package com.fiskmods.heroes.common.world.chunk;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenDensityAnomaly;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenQuantumMatter;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.common.compat.IProgressUpdate;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.BiomeGenBase;
import net.minecraft.world.level.chunk.LevelChunk;
import com.fiskmods.heroes.common.compat.IChunkProvider;
import com.fiskmods.heroes.client.compat.NoiseGenerator;
import com.fiskmods.heroes.client.compat.NoiseGeneratorOctaves;
import com.fiskmods.heroes.client.compat.NoiseGeneratorPerlin;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.fiskmods.heroes.common.compat.MinecraftForge;
import com.fiskmods.heroes.common.compat.event.TerrainGen;
import com.fiskmods.heroes.common.compat.event.DecorateBiomeEvent.Post;
import com.fiskmods.heroes.common.compat.event.PopulateChunkEvent.Pre;
import com.fiskmods.heroes.common.compat.event.PopulateChunkEvent.EventType;

public class ChunkProviderQR implements IChunkProvider {
   private Level level;
   private Random random;
   private NoiseGeneratorOctaves noiseGen1;
   private NoiseGeneratorOctaves noiseGen2;
   private NoiseGeneratorOctaves noiseGen3;
   private NoiseGeneratorPerlin noiseGen4;
   public NoiseGeneratorOctaves noiseGen5;
   public NoiseGeneratorOctaves noiseGen6;
   public NoiseGeneratorOctaves mobSpawnerNoise;
   private final double[] noiseField;
   private final float[] parabolicField;
   private BiomeGenBase[] biomesForGeneration;
   double[] noiseData1;
   double[] noiseData2;
   double[] noiseData3;
   double[] noiseData4;
   private Feature unstablePillarGen = new WorldGenQuantumMatter(ModBlocks.unstableQuantumMatter, 0, 16);
   private Feature unstableBlobGen = new WorldGenQuantumMatter(ModBlocks.unstableQuantumMatter, 1, 8);
   private Feature densitySpikeGen = new WorldGenDensityAnomaly(false);
   private Feature densityValleyGen = new WorldGenDensityAnomaly(true);
   private Feature tutriteGen = new WorldGenMinable(ModBlocks.tutriteOre, 3, ModBlocks.quantumMatter);

   public ChunkProviderQR(Level world, long seed) {
      this.level = world;
      this.random = new Random(seed);
      this.noiseGen1 = new NoiseGeneratorOctaves(this.random, 16);
      this.noiseGen2 = new NoiseGeneratorOctaves(this.random, 16);
      this.noiseGen3 = new NoiseGeneratorOctaves(this.random, 8);
      this.noiseGen4 = new NoiseGeneratorPerlin(this.random, 4);
      this.noiseGen5 = new NoiseGeneratorOctaves(this.random, 10);
      this.noiseGen6 = new NoiseGeneratorOctaves(this.random, 16);
      this.mobSpawnerNoise = new NoiseGeneratorOctaves(this.random, 8);
      this.noiseField = new double[825];
      this.parabolicField = new float[25];

      for (int j = -2; j <= 2; j++) {
         for (int k = -2; k <= 2; k++) {
            float f = 10.0F / Mth.sqrt(j * j + k * k + 0.2F);
            this.parabolicField[j + 2 + (k + 2) * 5] = f;
         }
      }

      NoiseGenerator[] noiseGens = new NoiseGenerator[]{
         this.noiseGen1, this.noiseGen2, this.noiseGen3, this.noiseGen4, this.noiseGen5, this.noiseGen6, this.mobSpawnerNoise
      };
      noiseGens = TerrainGen.getModdedNoiseGenerators(world, this.random, noiseGens);
      this.noiseGen1 = (NoiseGeneratorOctaves)noiseGens[0];
      this.noiseGen2 = (NoiseGeneratorOctaves)noiseGens[1];
      this.noiseGen3 = (NoiseGeneratorOctaves)noiseGens[2];
      this.noiseGen4 = (NoiseGeneratorPerlin)noiseGens[3];
      this.noiseGen5 = (NoiseGeneratorOctaves)noiseGens[4];
      this.noiseGen6 = (NoiseGeneratorOctaves)noiseGens[5];
      this.mobSpawnerNoise = (NoiseGeneratorOctaves)noiseGens[6];
   }

   public void generateBlocks(int chunkX, int chunkZ, Block[] data) {
      this.biomesForGeneration = this.level.getWorldChunkManager().getBiomesForGeneration(this.biomesForGeneration, chunkX * 4 - 2, chunkZ * 4 - 2, 10, 10);
      this.initializeNoiseField(chunkX * 4, 0, chunkZ * 4);
      short height = 256;
      byte waterHeight = 63;
      double d0 = 0.125;
      double d9 = 0.25;
      double d14 = 0.25;

      for (int i = 0; i < 4; i++) {
         for (int j = 0; j < 4; j++) {
            int i1 = ((i + 0) * 5 + j + 0) * 33;
            int j1 = ((i + 0) * 5 + j + 1) * 33;
            int k1 = ((i + 1) * 5 + j + 0) * 33;
            int l1 = ((i + 1) * 5 + j + 1) * 33;

            for (int k = 0; k < 32; k++) {
               double d1 = this.noiseField[i1 + k + 0];
               double d2 = this.noiseField[j1 + k + 0];
               double d3 = this.noiseField[k1 + k + 0];
               double d4 = this.noiseField[l1 + k + 0];
               double d5 = (this.noiseField[i1 + k + 1] - d1) * d0;
               double d6 = (this.noiseField[j1 + k + 1] - d2) * d0;
               double d7 = (this.noiseField[k1 + k + 1] - d3) * d0;
               double d8 = (this.noiseField[l1 + k + 1] - d4) * d0;

               for (int l = 0; l < 8; l++) {
                  double d10 = d1;
                  double d11 = d2;
                  double d12 = (d3 - d1) * d9;
                  double d13 = (d4 - d2) * d9;

                  for (int m = 0; m < 4; m++) {
                     int index = m + i * 4 << 12 | 0 + j * 4 << 8 | k * 8 + l;
                     index -= height;
                     double d16 = (d11 - d10) * d14;
                     double d15 = d10 - d16;

                     for (int n = 0; n < 4; n++) {
                        d15 += d16;
                        index += height;
                        int y = k * 8 + l;
                        if (y != 0 && y != 255) {
                           if (!(d15 - 0.1 * Math.max(Math.max(16 - y, y - 240), 0) < -0.4) && y != 1 && y != 255) {
                              data[index] = null;
                           } else {
                              data[index] = ModBlocks.quantumMatter;
                           }
                        } else {
                           data[index] = Blocks.bedrock;
                        }
                     }

                     d10 += d12;
                     d11 += d13;
                  }

                  d1 += d5;
                  d2 += d6;
                  d3 += d7;
                  d4 += d8;
               }
            }
         }
      }
   }

   public LevelChunk provideChunk(int chunkX, int chunkZ) {
      this.random.setSeed(chunkX * 341873128712L + chunkZ * 132897987541L);
      Block[] data = new Block[65536];
      byte[] meta = new byte[data.length];
      BiomeGenBase[] biomes = this.level.getWorldChunkManager().loadBlockGeneratorData(null, chunkX * 16, chunkZ * 16, 16, 16);
      this.generateBlocks(chunkX, chunkZ, data);
      LevelChunk chunk = new LevelChunk(this.level, data, meta, chunkX, chunkZ);
      byte[] bytes = chunk.getBiomeArray();

      for (int i = 0; i < bytes.length; i++) {
         bytes[i] = (byte)biomes[i].biomeID;
      }

      chunk.resetRelightChecks();
      return chunk;
   }

   private void initializeNoiseField(int x, int y, int z) {
      double d0 = 684.412;
      double d1 = 684.412;
      double d2 = 512.0;
      double d3 = 512.0;
      this.noiseData4 = this.noiseGen6.generateNoiseOctaves(this.noiseData4, x, z, 5, 5, 200.0, 200.0, 0.5);
      this.noiseData1 = this.noiseGen3.generateNoiseOctaves(this.noiseData1, x, y, z, 5, 33, 5, 8.55515, 4.277575, 8.55515);
      this.noiseData2 = this.noiseGen1.generateNoiseOctaves(this.noiseData2, x, y, z, 5, 33, 5, 684.412, 684.412, 684.412);
      this.noiseData3 = this.noiseGen2.generateNoiseOctaves(this.noiseData3, x, y, z, 5, 33, 5, 684.412, 684.412, 684.412);
      boolean flag1 = false;
      boolean flag = false;
      int l = 0;
      int i1 = 0;
      double d4 = 8.5;
      byte b0 = 2;

      for (int j1 = 0; j1 < 5; j1++) {
         for (int k1 = 0; k1 < 5; k1++) {
            float f = 0.0F;
            float f1 = 0.0F;
            float f2 = 0.0F;
            BiomeGenBase biome1 = this.biomesForGeneration[j1 + 2 + (k1 + 2) * 10];

            for (int l1 = -b0; l1 <= b0; l1++) {
               for (int i2 = -b0; i2 <= b0; i2++) {
                  BiomeGenBase biome2 = this.biomesForGeneration[j1 + l1 + 2 + (k1 + i2 + 2) * 10];
                  float f3 = biome2.minHeight;
                  float f4 = biome2.maxHeight;
                  float f5 = Mth.sin(this.parabolicField[l1 + 2 + (i2 + 2) * 5] / (f3 + 2.0F) * 10.0F) * 2.0F;
                  if (biome2.minHeight > biome1.minHeight) {
                     f5 /= 2.0F;
                  }

                  f += f4 * f5;
                  f1 += f3 * f5;
                  f2 += f5;
               }
            }

            f /= f2;
            f1 /= f2;
            f = f * 0.9F + 0.1F;
            f1 = (f1 * 4.0F - 1.0F) / 8.0F;
            double d12 = this.noiseData4[i1] / 8000.0;
            if (d12 < 0.0) {
               d12 = -d12 * 0.3;
            }

            d12 = d12 * 3.0 - 2.0;
            if (d12 < 0.0) {
               d12 /= 2.0;
               if (d12 < -1.0) {
                  d12 = -1.0;
               }

               d12 /= 1.4;
               d12 /= 2.0;
            } else {
               if (d12 > 1.0) {
                  d12 = 1.0;
               }

               d12 /= 8.0;
            }

            i1++;
            double d13 = f1;
            double d14 = f;
            d13 += d12 * 0.2;
            d13 = d13 * 8.5 / 8.0;
            double d5 = 8.5 + d13 * 4.0;

            for (int j2 = 0; j2 < 33; j2++) {
               double d6 = (j2 - d5) * 12.0 * 128.0 / 256.0 / d14;
               if (d6 < 0.0) {
                  d6 *= 4.0;
               }

               double d7 = this.noiseData2[l] / 512.0;
               double d8 = this.noiseData3[l] / 512.0;
               double d9 = (this.noiseData1[l] / 10.0 + 1.0) / 2.0;
               double d10 = Mth.denormalizeClamp(d7, d8, d9) - d6;
               if (j2 > 29) {
                  double d11 = (j2 - 29) / 3.0F;
                  d10 = d10 * (1.0 - d11) + -10.0 * d11;
               }

               this.noiseField[l] = Math.cos(d10 * Math.PI);
               l++;
            }
         }
      }
   }

   public LevelChunk loadChunk(int x, int z) {
      return this.provideChunk(x, z);
   }

   public boolean chunkExists(int x, int z) {
      return true;
   }

   public void populate(IChunkProvider provider, int chunkX, int chunkZ) {
      FallingBlock.fallInstantly = true;
      MinecraftForge.EVENT_BUS.post(new Pre(provider, this.level, this.level.random, chunkX, chunkZ, false));
      int x = chunkX * 16;
      int z = chunkZ * 16;
      if (TerrainGen.populate(provider, this.level, this.random, chunkX, chunkZ, false, EventType.CUSTOM)) {
         for (int i = 0; i < 24; i++) {
            int x1 = x + this.random.nextInt(16);
            int z1 = z + this.random.nextInt(16);
            int y = this.random.nextInt(240) + 16;
            this.unstablePillarGen.generate(this.level, this.random, x1, y, z1);
         }
      }

      if (TerrainGen.populate(provider, this.level, this.random, chunkX, chunkZ, false, EventType.CUSTOM)) {
         for (int i = 0; i < 32; i++) {
            int x1 = x + this.random.nextInt(16);
            int z1 = z + this.random.nextInt(16);
            int y = this.random.nextInt(256);
            this.unstableBlobGen.generate(this.level, this.random, x1, y, z1);
         }
      }

      MinecraftForge.EVENT_BUS.post(new com.fiskmods.heroes.common.compat.event.DecorateBiomeEvent.Pre(this.level, this.random, x, z));
      if (this.random.nextInt(16) == 0
         && TerrainGen.decorate(this.level, this.random, chunkX, chunkZ, com.fiskmods.heroes.common.compat.event.DecorateBiomeEvent.Decorate.EventType.CUSTOM)) {
         int x1 = x + this.random.nextInt(16);
         int z1 = z + this.random.nextInt(16);
         int y = 16 + this.random.nextInt(224);
         (this.random.nextInt(4) == 0 ? this.densitySpikeGen : this.densityValleyGen).generate(this.level, this.random, x1, y, z1);
      }

      if (TerrainGen.generateOre(
         this.level, this.random, this.tutriteGen, x, z, com.fiskmods.heroes.common.compat.event.OreGenEvent.GenerateMinable.EventType.CUSTOM
      )) {
         for (int i = 0; i < 10; i++) {
            int x1 = x + this.random.nextInt(16);
            int z1 = z + this.random.nextInt(16);
            int y = this.random.nextInt(256);
            this.tutriteGen.generate(this.level, this.random, x1, y, z1);
         }
      }

      BiomeGenBase biome = this.level.getBiomeGenForCoords(x + 16, z + 16);
      biome.decorate(this.level, this.level.random, x, z);
      MinecraftForge.EVENT_BUS.post(new Post(this.level, this.random, x, z));
      MinecraftForge.EVENT_BUS
         .post(new com.fiskmods.heroes.common.compat.event.PopulateChunkEvent.Post(provider, this.level, this.level.random, chunkX, chunkZ, false));
      FallingBlock.fallInstantly = false;
   }

   public boolean saveChunks(boolean b, IProgressUpdate progressUpdate) {
      return true;
   }

   public void saveExtraData() {
   }

   public boolean unloadQueuedChunks() {
      return false;
   }

   public boolean canSave() {
      return true;
   }

   public String makeString() {
      return "RandomLevelSource";
   }

   public List getPossibleCreatures(MobCategory type, int x, int y, int z) {
      return Collections.EMPTY_LIST;
   }

   public ChunkPosition findClosestStructure(Level world, String s, int x, int y, int z) {
      return null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(int x, int z) {
   }
}
