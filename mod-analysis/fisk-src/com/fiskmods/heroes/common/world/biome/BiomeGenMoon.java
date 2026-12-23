package com.fiskmods.heroes.common.world.biome;

import com.fiskmods.heroes.common.block.ModBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenMoon extends BiomeGenBase {
   public BiomeGenMoon(int id) {
      super(id);
      this.field_76761_J.clear();
      this.field_76762_K.clear();
      this.field_76755_L.clear();
      this.field_82914_M.clear();
      this.field_76752_A = ModBlocks.lunarSoil;
      this.field_76753_B = ModBlocks.compactedLunarSoil;
   }

   @SideOnly(Side.CLIENT)
   public int func_76731_a(float temp) {
      return 0;
   }

   public BiomeDecorator func_76729_a() {
      return new BiomeDecoratorEmpty();
   }

   public void func_150573_a(World world, Random rand, Block[] blocks, byte[] metadata, int x, int z, double noise) {
      Block top = this.field_76752_A;
      Block filler = this.field_76753_B;
      boolean flag = true;
      byte meta = (byte)(this.field_150604_aj & 0xFF);
      int layerRemaining = -1;
      int maxLayers = (int)(noise / 3.0 + 3.0 + rand.nextDouble() * 2.0);
      int chunkOffsetX = x & 15;
      int chunkOffsetZ = z & 15;
      int k1 = blocks.length / 256;

      for (int y = 255; y >= 0; y--) {
         int index = (chunkOffsetZ * 16 + chunkOffsetX) * k1 + y;
         if (y <= rand.nextInt(5)) {
            blocks[index] = Blocks.field_150357_h;
         } else {
            Block prev = blocks[index];
            if (prev == null || prev.func_149688_o() == Material.field_151579_a) {
               layerRemaining = -1;
            } else if (prev == ModBlocks.lunarRock) {
               if (layerRemaining == -1) {
                  layerRemaining = maxLayers;
                  if (y >= 62) {
                     blocks[index] = top;
                     metadata[index] = meta;
                  } else if (y < 56 - maxLayers) {
                     top = null;
                     filler = Blocks.field_150348_b;
                     blocks[index] = Blocks.field_150351_n;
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
