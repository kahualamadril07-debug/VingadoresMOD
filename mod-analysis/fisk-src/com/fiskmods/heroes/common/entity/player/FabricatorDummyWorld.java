package com.fiskmods.heroes.common.entity.player;

import java.io.File;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.WorldSettings.GameType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;

public class FabricatorDummyWorld extends World {
   public static final FabricatorDummyWorld INSTANCE = new FabricatorDummyWorld();

   private FabricatorDummyWorld() {
      super(new ISaveHandler() {
         public void func_75755_a(WorldInfo info, NBTTagCompound tag) {
         }

         public void func_75761_a(WorldInfo info) {
         }

         public WorldInfo func_75757_d() {
            return null;
         }

         public String func_75760_g() {
            return null;
         }

         public File func_75765_b() {
            return null;
         }

         public IPlayerFileData func_75756_e() {
            return null;
         }

         public File func_75758_b(String name) {
            return null;
         }

         public IChunkLoader func_75763_a(WorldProvider provider) {
            return null;
         }

         public void func_75759_a() {
         }

         public void func_75762_c() throws MinecraftException {
         }
      }, "Dummy World", new WorldSettings(0L, GameType.SURVIVAL, true, false, WorldType.field_77137_b), null, null);
   }

   public boolean func_72935_r() {
      return true;
   }

   public boolean func_72896_J() {
      return false;
   }

   public boolean func_72911_I() {
      return false;
   }

   public Block func_147439_a(int x, int y, int z) {
      return Blocks.field_150350_a;
   }

   public int func_72805_g(int x, int y, int z) {
      return 0;
   }

   protected IChunkProvider func_72970_h() {
      return null;
   }

   protected int func_152379_p() {
      return 0;
   }

   public Entity func_73045_a(int id) {
      return null;
   }
}
