package com.fiskmods.heroes.common.entity.player;

import java.io.File;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.MinecraftException;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.dimension.LevelStem;
import net.minecraft.world.level.WorldSettings;
import net.minecraft.world.level.WorldType;
import net.minecraft.world.level.WorldSettings.GameType;
import net.minecraft.world.level.level.chunk.IChunkProvider;
import net.minecraft.world.level.level.chunk.storage.IChunkLoader;
import net.minecraft.world.level.level.storage.IPlayerFileData;
import net.minecraft.world.level.level.storage.ISaveHandler;
import net.minecraft.world.level.level.storage.WorldInfo;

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
      }, "Dummy World", new WorldSettings(0L, GameType.SURVIVAL, true, false, WorldType.DEFAULT), null, null);
   }

   public boolean isDaytime() {
      return true;
   }

   public boolean isRaining() {
      return false;
   }

   public boolean isThundering() {
      return false;
   }

   public Block getBlock(int x, int y, int z) {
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
