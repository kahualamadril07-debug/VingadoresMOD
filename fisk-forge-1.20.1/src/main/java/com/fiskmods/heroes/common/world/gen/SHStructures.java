package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.world.structure.StructureGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.registries.GameData;
import java.util.Random;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.WorldType;
import net.minecraft.world.level.level.chunk.IChunkProvider;
import net.minecraft.world.level.level.storage.WorldInfo;

public enum SHStructures implements IWorldGenerator {
   INSTANCE;

   SHStructures() {
   }

   public static void register() {
      GameRegistry.registerWorldGenerator(INSTANCE, 0);
   }

   public void generate(Random random, int chunkX, int chunkZ, Level world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      LevelData info = world.getWorldInfo();
      if (world.provider.isSurfaceWorld() && info.getTerrainType() != WorldType.FLAT && info.isMapFeaturesEnabled()) {
         StructureGenerator.generateStructures(world, random, chunkX, chunkZ);
      }
   }
}
