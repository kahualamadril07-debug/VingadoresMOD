package com.fiskmods.heroes.common.compat;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/** Classe abstrata fiel de net.minecraft.world.WorldProvider (1.7.10) — removida no 1.20.1. */
public abstract class WorldProvider {
   public Level worldObj;
   public DimensionType dimensionType;
   public int dimensionId;
   public boolean isHellWorld;
   public boolean canRespawnHere;
   public boolean isSurfaceWorld;

   public abstract IChunkProvider createChunkProvider();
   public abstract void registerWorldChunkManager();
   public boolean canCoordinateBeSpawn(int x, int z) { return true; }
   public boolean canDoLightning(Object chunk) { return true; }
   public boolean canDoRainSnowIce(Object chunk) { return true; }
   public double getMovementFactor() { return 1.0; }
   public String getDimensionName() { return "Overworld"; }
   public String getSaveFolder() { return null; }
   public double getHorizon() { return 63.0; }
   public boolean canRespawnHere() { return this.canRespawnHere; }
   public boolean isSurfaceWorld() { return this.isSurfaceWorld; }
   public void setDimension(int dim) { this.dimensionId = dim; }
}
