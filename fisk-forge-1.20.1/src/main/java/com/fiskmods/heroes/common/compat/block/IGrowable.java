package com.fiskmods.heroes.common.compat.block;

/** Interface fiel de net.minecraft.block.IGrowable (1.7.10) — virou BonemealableBlock no 1.20.1. */
public interface IGrowable {
   boolean func_149851_a(Object world, int x, int y, int z, boolean isClient);
   boolean func_149852_a(Object world, Object rand, int x, int y, int z);
   void func_149853_b(Object world, Object rand, int x, int y, int z);
}
