package com.fiskmods.heroes.common.world.biome;

import com.fiskmods.heroes.common.block.ModBlocks;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenQuantumRealm extends BiomeGenBase {
   public BiomeGenQuantumRealm(int id) {
      super(id);
      this.field_76761_J.clear();
      this.field_76762_K.clear();
      this.field_76755_L.clear();
      this.field_82914_M.clear();
      this.field_76752_A = this.field_76753_B = ModBlocks.quantumMatter;
   }

   @SideOnly(Side.CLIENT)
   public int func_76731_a(float temp) {
      return 0;
   }

   public BiomeDecorator func_76729_a() {
      return new BiomeDecoratorEmpty();
   }
}
