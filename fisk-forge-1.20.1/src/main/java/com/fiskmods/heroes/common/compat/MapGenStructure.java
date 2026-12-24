package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.world.gen.MapGenStructure (1.7.10). */
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

public abstract class MapGenStructure {
   protected Level worldObj;
   public boolean canSpawnStructureAtCoords(int x, int z) { return false; }
   protected Object getStructureStart(int x, int z) { return null; }
   public BlockPos getNearestInstance(Level level, String name, BlockPos pos) { return null; }
}
