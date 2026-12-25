package com.fiskmods.heroes.common.world.biome;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.common.compat.BiomeDecorator;
import com.fiskmods.heroes.common.compat.BiomeGenBase;

public class BiomeGenQuantumRealm extends BiomeGenBase {
   public BiomeGenQuantumRealm(int id) {
      super(id);
      this.spawnableMonsterList.clear();
      this.spawnableCreatureList.clear();
      this.spawnableWaterCreatureList.clear();
      this.spawnableCaveCreatureList.clear();
      this.topBlock = this.fillerBlock = ModBlocks.quantumMatter;
   }

   @SideOnly(Side.CLIENT)
   public int getSkyColorByTemp(float temp) {
      return 0;
   }

   public BiomeDecorator createBiomeDecorator() {
      return new BiomeDecoratorEmpty();
   }
}
