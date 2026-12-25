package com.fiskmods.heroes.common.entity.player;

import java.io.File;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.MinecraftException;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.LevelSettings;
import com.fiskmods.heroes.client.compat.WorldType;
import net.minecraft.world.level.GameType;
import com.fiskmods.heroes.common.compat.IChunkProvider;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelData;

public class FabricatorDummyWorld extends Level {
   public static final FabricatorDummyWorld INSTANCE = new FabricatorDummyWorld();

   private FabricatorDummyWorld() {
      super(new ISaveHandler() {
         public void saveWorldInfoWithPlayer(LevelData info, CompoundTag tag) {
         }

         public void saveWorldInfo(LevelData info) {
         }

         public LevelData loadWorldInfo() {
            return null;
         }

         public String getWorldDirectoryName() {
            return null;
         }

         public File getWorldDirectory() {
            return null;
         }

         public IPlayerFileData getPlayerNBTManager() {
            return null;
         }

         public File getMapFileFromName(String name) {
            return null;
         }

         public IChunkLoader getChunkLoader(WorldProvider provider) {
            return null;
         }

         public void flush() {
         }

         public void checkSessionLock() throws MinecraftException {
         }
      }, "Dummy World", new WorldSettings(0L, GameType.SURVIVAL, true, false, WorldOptions.DEFAULT), null, null);
   }

   public boolean isDay() {
      return true;
   }

   public boolean isRaining() {
      return false;
   }

   public boolean isThundering() {
      return false;
   }

   public Block getBlockState(int x, int y, int z) {
      return Blocks.air;
   }

   public int getBlockMetadata(int x, int y, int z) {
      return 0;
   }

   protected IChunkProvider createChunkProvider() {
      return null;
   }

   protected int getRenderDistanceChunks() {
      return 0;
   }

   public Entity getEntityByID(int id) {
      return null;
   }
}
