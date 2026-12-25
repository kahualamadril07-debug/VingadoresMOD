package com.fiskmods.heroes.common.world.biome;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.BiomeDecorator;
import com.fiskmods.heroes.common.compat.BiomeGenBase;

public class BiomeGenMoon extends BiomeGenBase {
   public BiomeGenMoon(int id) {
      super(id);
      this.spawnableMonsterList.clear();
      this.spawnableCreatureList.clear();
      this.spawnableWaterCreatureList.clear();
      this.spawnableCaveCreatureList.clear();
      this.topBlock = ModBlocks.lunarSoil;
      this.fillerBlock = ModBlocks.compactedLunarSoil;
   }

   @SideOnly(Side.CLIENT)
   public int getSkyColorByTemp(float temp) {
      return 0;
   }

   public BiomeDecorator createBiomeDecorator() {
      return new BiomeDecoratorEmpty();
   }

   public void genTerrainBlocks(Level world, Random random, Block[] blocks, byte[] metadata, int x, int z, double noise) {
      Block top = this.topBlock;
      Block filler = this.fillerBlock;
      boolean flag = true;
      byte meta = (byte)(this.topBlockMetadata & 0xFF);
      int layerRemaining = -1;
      int maxLayers = (int)(noise / 3.0 + 3.0 + random.nextDouble() * 2.0);
      int chunkOffsetX = x & 15;
      int chunkOffsetZ = z & 15;
      int k1 = blocks.length / 256;

      for (int y = 255; y >= 0; y--) {
         int index = (chunkOffsetZ * 16 + chunkOffsetX) * k1 + y;
         if (y <= random.nextInt(5)) {
            blocks[index] = Blocks.bedrock;
         } else {
            Block prev = blocks[index];
            if (prev == null || prev.defaultBlockState() == Material.air) {
               layerRemaining = -1;
            } else if (prev == ModBlocks.lunarRock) {
               if (layerRemaining == -1) {
                  layerRemaining = maxLayers;
                  if (y >= 62) {
                     blocks[index] = top;
                     metadata[index] = meta;
                  } else if (y < 56 - maxLayers) {
                     top = null;
                     filler = Blocks.stone;
                     blocks[index] = Blocks.gravel;
                  } else {
                     blocks[index] = filler;
                  }
               } else if (layerRemaining > 0) {
                  layerRemaining--;
                  blocks[index] = filler;
               }
            }
         }
      }
   }
}
