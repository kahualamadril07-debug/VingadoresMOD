package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.world.structure.StructureGenerator;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.WorldInfo;

public enum SHStructures implements IWorldGenerator {
   INSTANCE;

   SHStructures() {
   }

   public static void register() {
      GameRegistry.registerWorldGenerator(INSTANCE, 0);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      WorldInfo info = world.func_72912_H();
      if (world.field_73011_w.func_76569_d() && info.func_76067_t() != WorldType.field_77138_c && info.func_76089_r()) {
         StructureGenerator.generateStructures(world, random, chunkX, chunkZ);
      }
   }
}
