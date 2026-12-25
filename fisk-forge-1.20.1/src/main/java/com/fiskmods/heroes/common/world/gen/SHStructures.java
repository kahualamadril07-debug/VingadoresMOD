package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.world.structure.StructureGenerator;
import com.fiskmods.heroes.common.compat.IWorldGenerator;
import com.fiskmods.heroes.common.compat.GameRegistry;
import java.util.Random;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.WorldType;
import com.fiskmods.heroes.common.compat.IChunkProvider;
import net.minecraft.world.level.storage.LevelData;

public enum SHStructures implements IWorldGenerator {
   INSTANCE;

   SHStructures() {
   }

   public static void register() {
      GameRegistry.registerWorldGenerator(INSTANCE, 0);
   }

   public void generate(Random random, int chunkX, int chunkZ, Level world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      LevelData info = world.getLevelData();
      if (world.provider.isSurfaceWorld() && info.getTerrainType() != WorldOptions.FLAT && info.isMapFeaturesEnabled()) {
         StructureGenerator.generateStructures(world, random, chunkX, chunkZ);
      }
   }
}
