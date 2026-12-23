package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.client.SkyRendererMoon;
import com.fiskmods.heroes.common.world.biome.ModBiomes;
import com.fiskmods.heroes.common.world.biome.WorldChunkManagerDim;
import com.fiskmods.heroes.common.world.chunk.ChunkProviderMoon;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.dimension.LevelStem;
import net.minecraft.world.level.level.chunk.Chunk;
import net.minecraft.world.level.level.chunk.IChunkProvider;

public class WorldProviderMoon extends WorldProvider {
   public WorldProviderMoon() {
   }

   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerDim(ModBiomes.MOON);
      this.dimensionId = ModDimensions.MOON_ID;
      this.hasNoSky = false;
      if (this.worldObj.isRemote) {
         this.setSkyRenderer(new SkyRendererMoon());
      }
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderMoon(this.worldObj, this.worldObj.getSeed());
   }

   public static float cycle(long time, float partialTicks) {
      return ((float)time + partialTicks - 6000.0F) / 24000.0F - 0.5F;
   }

   public float calculateCelestialAngle(long time, float partialTicks) {
      return 1.0F - cycle(time, partialTicks) / 8.0F % 1.0F;
   }

   public float getSunBrightnessFactor(float partialTicks) {
      float angle = 1.0F - this.calculateCelestialAngle(this.worldObj.getWorldTime(), partialTicks);
      return Mth.clamp_float(1.0F - (Mth.cos((angle + 0.5F) * (float) Math.PI * 2.0F) * 1.5F + 1.0F), 0.0F, 1.0F);
   }

   @SideOnly(Side.CLIENT)
   public float getSunBrightness(float partialTicks) {
      return this.getSunBrightnessFactor(partialTicks);
   }

   @SideOnly(Side.CLIENT)
   public float[] calcSunriseSunsetColors(float f, float f1) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getFogColor(float angle, float partialTicks) {
      return Vec3.createVectorHelper(0.0, 0.0, 0.0);
   }

   public double getMovementFactor() {
      return 1.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean isSkyColored() {
      return false;
   }

   public boolean canRespawnHere() {
      return false;
   }

   public boolean isSurfaceWorld() {
      return false;
   }

   public boolean canSnowAt(int x, int y, int z, boolean checkLight) {
      return false;
   }

   public boolean canDoLightning(Chunk chunk) {
      return false;
   }

   public boolean canDoRainSnowIce(Chunk chunk) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public float getCloudHeight() {
      return super.getCloudHeight();
   }

   public boolean canMineBlock(Player player, int x, int y, int z) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getSkyColor(Entity cameraEntity, float partialTicks) {
      return Vec3.createVectorHelper(0.0, 0.0, 0.0);
   }

   public boolean canCoordinateBeSpawn(int x, int z) {
      return this.worldObj.getTopBlock(x, z).getMaterial().blocksMovement();
   }

   public int getAverageGroundLevel() {
      return 100;
   }

   @SideOnly(Side.CLIENT)
   public boolean doesXZShowFog(int x, int z) {
      return super.doesXZShowFog(x, z);
   }

   public String getDimensionName() {
      return "The Moon";
   }
}
