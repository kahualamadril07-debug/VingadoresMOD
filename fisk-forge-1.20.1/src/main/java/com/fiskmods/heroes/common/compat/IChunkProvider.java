package com.fiskmods.heroes.common.compat;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.BlockPos;

/** Interface fiel de net.minecraft.world.chunk.IChunkProvider (1.7.10) — removida no 1.20.1. */
public interface IChunkProvider {
   LevelChunk provideChunk(int x, int z);
   LevelChunk loadChunk(int x, int z);
   boolean chunkExists(int x, int z);
   void populate(IChunkProvider provider, int x, int z);
   boolean saveChunks(boolean saveAll, Object progressUpdate);
   boolean unloadQueuedChunks();
   boolean canSave();
   String makeString();
   java.util.List getPossibleCreatures(Object creatureType, int x, int y, int z);
   BlockPos findNearestStructure(Level level, String name, BlockPos pos);
   int getLoadedChunkCount();
   void recreateStructures(int x, int z);
}
