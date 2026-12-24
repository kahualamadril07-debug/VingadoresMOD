package com.fiskmods.heroes.common.compat;

import java.util.Random;
import net.minecraft.world.level.Level;

/** Stub fiel de net.minecraft.world.gen.IWorldGenerator (1.7.10). */
public interface IWorldGenerator {
   void generate(Random random, int chunkX, int chunkZ, Level world, Object chunkGenerator, Object chunkProvider);
}
