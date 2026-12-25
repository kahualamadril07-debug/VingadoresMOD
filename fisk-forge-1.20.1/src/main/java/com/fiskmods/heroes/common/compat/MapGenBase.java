package com.fiskmods.heroes.common.compat;

import net.minecraft.world.level.Level;

/** Classe abstrata fiel de net.minecraft.world.gen.MapGenBase (1.7.10) — removida no 1.20.1. */
public abstract class MapGenBase {
   protected int range = 8;
   protected Object rand;
   protected Level worldObj;

   public void generate(Object chunkProvider, Level world, int chunkX, int chunkZ, Object primer) { }
   protected void recursiveGenerate(Level world, int chunkX, int chunkZ, int originalX, int originalZ, Object primer) { }
}
