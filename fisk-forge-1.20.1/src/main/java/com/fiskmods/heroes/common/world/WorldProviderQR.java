package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.common.world.biome.ModBiomes;
import com.fiskmods.heroes.common.world.biome.WorldChunkManagerDim;
import com.fiskmods.heroes.common.world.chunk.ChunkProviderQR;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.dimension.LevelStem;
import net.minecraft.world.level.level.chunk.IChunkProvider;

public class WorldProviderQR extends WorldProvider {
   public WorldProviderQR() {
   }

   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerDim(ModBiomes.QUANTUM_REALM);
      this.dimensionId = ModDimensions.QUANTUM_REALM_ID;
      this.hasNoSky = true;
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderQR(this.worldObj, this.worldObj.getSeed());
   }

   @SideOnly(Side.CLIENT)
   public float[] calcSunriseSunsetColors(float f, float f1) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getFogColor(float f, float f1) {
      return Vec3.createVectorHelper(0.2, 0.5, 0.3);
   }

   public double getMovementFactor() {
      return 1.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean isSkyColored() {
      return true;
   }

   public boolean canRespawnHere() {
      return false;
   }

   public boolean isSurfaceWorld() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public float getCloudHeight() {
      return 8.0F;
   }

   public boolean canMineBlock(Player player, int x, int y, int z) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getSkyColor(Entity cameraEntity, float partialTicks) {
      return Vec3.createVectorHelper(0.2, 0.25, 0.2);
   }

   public boolean canCoordinateBeSpawn(int x, int z) {
      return this.worldObj.getTopBlock(x, z).getMaterial().blocksMovement();
   }

   public int getAverageGroundLevel() {
      return 128;
   }

   @SideOnly(Side.CLIENT)
   public boolean doesXZShowFog(int x, int z) {
      return true;
   }

   public String getDimensionName() {
      return "Quantum Realm";
   }
}
