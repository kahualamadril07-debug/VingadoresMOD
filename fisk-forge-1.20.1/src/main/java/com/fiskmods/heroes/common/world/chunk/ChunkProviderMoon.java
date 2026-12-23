package com.fiskmods.heroes.common.world.chunk;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.world.gen.MapGenMoonCrater;
import com.fiskmods.heroes.common.world.gen.MapGenMoonRavine;
import com.fiskmods.heroes.common.world.gen.SHWorldGen;
import com.fiskmods.heroes.common.world.gen.feature.WorldGenMoonshrooms;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockFalling;
import net.minecraft.world.level.entity.EnumCreatureType;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.biome.Biome;
import net.minecraft.world.level.level.chunk.Chunk;
import net.minecraft.world.level.level.chunk.IChunkProvider;
import net.minecraft.world.level.level.levelgen.MapGenBase;
import net.minecraft.world.level.level.levelgen.NoiseGenerator;
import net.minecraft.world.level.level.levelgen.NoiseGeneratorOctaves;
import net.minecraft.world.level.level.levelgen.NoiseGeneratorPerlin;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.TerrainGen;
import net.minecraftforge.event.level.ChunkProviderEvent.ReplaceBiomeBlocks;
import net.minecraftforge.event.level.InitMapGenEvent.EventType;
import net.minecraftforge.event.level.PopulateChunkEvent.Post;
import net.minecraftforge.event.level.PopulateChunkEvent.Pre;

public class ChunkProviderMoon implements IChunkProvider {
   private Level worldObj;
   private Random rand;
   private NoiseGeneratorOctaves field_147431_j;
   private NoiseGeneratorOctaves field_147432_k;
   private NoiseGeneratorOctaves field_147429_l;
   private NoiseGeneratorPerlin field_147430_m;
   public NoiseGeneratorOctaves noiseGen5;
   private final double[] field_147434_q;
   private final float[] parabolicField;
   private double[] stoneNoise = new double[256];
   private MapGenBase caveGenerator = new MapGenMoonCrater();
   private MapGenBase ravineGenerator = new MapGenMoonRavine();
   private Biome[] biomesForGeneration;
   double[] field_147427_d;
   double[] field_147428_e;
   double[] field_147425_f;
   double[] field_147426_g;
   private WorldGenerator moonshroomGen = new WorldGenMoonshrooms(ModBlocks.moonshroom);

   public ChunkProviderMoon(Level world, long seed) {
      this.worldObj = world;
      this.rand = new Random(seed);
      this.field_147431_j = new NoiseGeneratorOctaves(this.rand, 16);
      this.field_147432_k = new NoiseGeneratorOctaves(this.rand, 16);
      this.field_147429_l = new NoiseGeneratorOctaves(this.rand, 8);
      this.field_147430_m = new NoiseGeneratorPerlin(this.rand, 4);
      this.noiseGen5 = new NoiseGeneratorOctaves(this.rand, 16);
      this.field_147434_q = new double[825];
      this.parabolicField = new float[25];

      for (int j = -2; j <= 2; j++) {
         for (int k = -2; k <= 2; k++) {
            float f = 10.0F / Mth.sqrt_float(j * j + k * k + 0.2F);
            this.parabolicField[j + 2 + (k + 2) * 5] = f;
         }
      }

      this.caveGenerator = TerrainGen.getModdedMapGen(this.caveGenerator, EventType.CUSTOM);
      this.ravineGenerator = TerrainGen.getModdedMapGen(this.ravineGenerator, EventType.RAVINE);
      NoiseGenerator[] noiseGens = new NoiseGenerator[]{this.field_147431_j, this.field_147432_k, this.field_147429_l, this.field_147430_m, this.noiseGen5};
      noiseGens = TerrainGen.getModdedNoiseGenerators(world, this.rand, noiseGens);
      this.field_147431_j = (NoiseGeneratorOctaves)noiseGens[0];
      this.field_147432_k = (NoiseGeneratorOctaves)noiseGens[1];
      this.field_147429_l = (NoiseGeneratorOctaves)noiseGens[2];
      this.field_147430_m = (NoiseGeneratorPerlin)noiseGens[3];
      this.noiseGen5 = (NoiseGeneratorOctaves)noiseGens[4];
   }

   public void generateTerrain(int chunkX, int chunkZ, Block[] blocks) {
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().getBiomesForGeneration(this.biomesForGeneration, chunkX * 4 - 2, chunkZ * 4 - 2, 10, 10);
      this.generateNoise(chunkX * 4, 0, chunkZ * 4);
      short height = 256;

      for (int k = 0; k < 4; k++) {
         int l = k * 5;
         int i1 = (k + 1) * 5;

         for (int j1 = 0; j1 < 4; j1++) {
            int k1 = (l + j1) * 33;
            int l1 = (l + j1 + 1) * 33;
            int i2 = (i1 + j1) * 33;
            int j2 = (i1 + j1 + 1) * 33;

            for (int k2 = 0; k2 < 32; k2++) {
               double d0 = 0.125;
               double d1 = this.field_147434_q[k1 + k2];
               double d2 = this.field_147434_q[l1 + k2];
               double d3 = this.field_147434_q[i2 + k2];
               double d4 = this.field_147434_q[j2 + k2];
               double d5 = (this.field_147434_q[k1 + k2 + 1] - d1) * d0;
               double d6 = (this.field_147434_q[l1 + k2 + 1] - d2) * d0;
               double d7 = (this.field_147434_q[i2 + k2 + 1] - d3) * d0;
               double d8 = (this.field_147434_q[j2 + k2 + 1] - d4) * d0;

               for (int l2 = 0; l2 < 8; l2++) {
                  double d9 = 0.25;
                  double d10 = d1;
                  double d11 = d2;
                  double d12 = (d3 - d1) * d9;
                  double d13 = (d4 - d2) * d9;

                  for (int i3 = 0; i3 < 4; i3++) {
                     int index = i3 + k * 4 << 12 | 0 + j1 * 4 << 8 | k2 * 8 + l2;
                     index -= height;
                     double d14 = 0.25;
                     double d16 = (d11 - d10) * d14;
                     double d15 = d10 - d16;

                     for (int k3 = 0; k3 < 4; k3++) {
                        if ((d15 += d16) > 1.5) {
                           blocks[index += height] = ModBlocks.lunarRock;
                        } else {
                           blocks[index += height] = null;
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

   public void replaceBlocksForBiome(int chunkX, int chunkZ, Block[] blocks, byte[] metadata, Biome[] biomes) {
      ReplaceBiomeBlocks event = new ReplaceBiomeBlocks(this, chunkX, chunkZ, blocks, metadata, biomes, this.worldObj);
      MinecraftForge.EVENT_BUS.post(event);
      if (event.getResult() != Result.DENY) {
         double d0 = 0.03125;
         this.stoneNoise = this.field_147430_m.func_151599_a(this.stoneNoise, chunkX * 16, chunkZ * 16, 16, 16, d0 * 2.0, d0 * 2.0, 1.0);

         for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
               Biome biome = biomes[l + k * 16];
               biome.genTerrainBlocks(this.worldObj, this.rand, blocks, metadata, chunkX * 16 + k, chunkZ * 16 + l, this.stoneNoise[l + k * 16]);
            }
         }
      }
   }

   public Chunk loadChunk(int chunkX, int chunkZ) {
      return this.provideChunk(chunkX, chunkZ);
   }

   public Chunk provideChunk(int chunkX, int chunkZ) {
      this.rand.setSeed(chunkX * 341873128712L + chunkZ * 132897987541L);
      Block[] blocks = new Block[65536];
      byte[] metadata = new byte[65536];
      this.generateTerrain(chunkX, chunkZ, blocks);
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, chunkX * 16, chunkZ * 16, 16, 16);
      this.caveGenerator.generate(this, this.worldObj, chunkX, chunkZ, blocks);
      this.replaceBlocksForBiome(chunkX, chunkZ, blocks, metadata, this.biomesForGeneration);
      this.ravineGenerator.generate(this, this.worldObj, chunkX, chunkZ, blocks);
      Chunk chunk = new Chunk(this.worldObj, blocks, metadata, chunkX, chunkZ);
      byte[] biomeArray = chunk.getBiomeArray();

      for (int i = 0; i < biomeArray.length; i++) {
         biomeArray[i] = (byte)this.biomesForGeneration[i].biomeID;
      }

      chunk.generateSkylightMap();
      return chunk;
   }

   private void generateNoise(int p_147423_1_, int p_147423_2_, int p_147423_3_) {
      double d0 = 684.412;
      double d1 = 684.412;
      double d2 = 512.0;
      double d3 = 512.0;
      this.field_147426_g = this.noiseGen5.generateNoiseOctaves(this.field_147426_g, p_147423_1_, p_147423_3_, 5, 5, 200.0, 200.0, 0.5);
      this.field_147427_d = this.field_147429_l.generateNoiseOctaves(this.field_147427_d, p_147423_1_, p_147423_2_, p_147423_3_, 5, 33, 5, 8.55515, 4.277575, 8.55515);
      this.field_147428_e = this.field_147431_j.generateNoiseOctaves(this.field_147428_e, p_147423_1_, p_147423_2_, p_147423_3_, 5, 33, 5, 684.412, 684.412, 684.412);
      this.field_147425_f = this.field_147432_k.generateNoiseOctaves(this.field_147425_f, p_147423_1_, p_147423_2_, p_147423_3_, 5, 33, 5, 684.412, 684.412, 684.412);
      boolean flag1 = false;
      boolean flag = false;
      int l = 0;
      int i1 = 0;
      double d4 = 8.5;

      for (int j1 = 0; j1 < 5; j1++) {
         for (int k1 = 0; k1 < 5; k1++) {
            float f = 0.0F;
            float f1 = 0.0F;
            float f2 = 0.0F;
            byte b0 = 2;
            Biome biomegenbase = this.biomesForGeneration[j1 + 2 + (k1 + 2) * 10];

            for (int l1 = -b0; l1 <= b0; l1++) {
               for (int i2 = -b0; i2 <= b0; i2++) {
                  Biome biome = this.biomesForGeneration[j1 + l1 + 2 + (k1 + i2 + 2) * 10];
                  float f3 = biome.minHeight;
                  float f4 = biome.maxHeight;
                  float f5 = this.parabolicField[l1 + 2 + (i2 + 2) * 5] / (f3 + 2.0F);
                  if (biome.minHeight > biomegenbase.minHeight) {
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
            double d12 = this.field_147426_g[i1] / 8000.0;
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

               double d7 = this.field_147428_e[l] / 512.0;
               double d8 = this.field_147425_f[l] / 512.0;
               double d9 = (this.field_147427_d[l] / 10.0 + 1.0) / 2.0;
               double d10 = Mth.denormalizeClamp(d7, d8, d9) - d6;
               if (j2 > 29) {
                  double d11 = (j2 - 29) / 3.0F;
                  d10 = d10 * (1.0 - d11) + -10.0 * d11;
               }

               this.field_147434_q[l] = d10;
               l++;
            }
         }
      }
   }

   public boolean chunkExists(int x, int z) {
      return true;
   }

   public void populate(IChunkProvider provider, int chunkX, int chunkZ) {
      this.rand.setSeed(this.worldObj.getSeed());
      long i1 = this.rand.nextLong() / 2L * 2L + 1L;
      long j1 = this.rand.nextLong() / 2L * 2L + 1L;
      this.rand.setSeed(chunkX * i1 + chunkZ * j1 ^ this.worldObj.getSeed());
      BlockFalling.fallInstantly = true;
      MinecraftForge.EVENT_BUS.post(new Pre(provider, this.worldObj, this.rand, chunkX, chunkZ, false));
      int x = chunkX * 16;
      int z = chunkZ * 16;
      SHWorldGen.INSTANCE.moonIronBlobGen.generate(this.worldObj, this.rand, x, z);
      SHWorldGen.INSTANCE.moonIronVeinGen.generate(this.worldObj, this.rand, x, z);
      SHWorldGen.INSTANCE.moonTitaniumBlobGen.generate(this.worldObj, this.rand, x, z);
      SHWorldGen.INSTANCE.moonTitaniumVeinGen.generate(this.worldObj, this.rand, x, z);
      SHWorldGen.INSTANCE.moonRedstoneGen.generate(this.worldObj, this.rand, x, z);
      SHWorldGen.INSTANCE.moonOlivineGen.generate(this.worldObj, this.rand, x, z);

      for (int i = 0; i < 32; i++) {
         int x1 = x + this.rand.nextInt(16) + 8;
         int z1 = z + this.rand.nextInt(16) + 8;
         int y1 = 4 + this.rand.nextInt(48) + this.rand.nextInt(4) * this.rand.nextInt(8);
         this.moonshroomGen.generate(this.worldObj, this.rand, x1, y1, z1);
      }

      MinecraftForge.EVENT_BUS.post(new Post(provider, this.worldObj, this.rand, chunkX, chunkZ, false));
      BlockFalling.fallInstantly = false;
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

   public List getPossibleCreatures(EnumCreatureType type, int x, int y, int z) {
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
