package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.client.SkyRendererMoon;
import com.fiskmods.heroes.common.world.biome.ModBiomes;
import com.fiskmods.heroes.common.world.biome.WorldChunkManagerDim;
import com.fiskmods.heroes.common.world.chunk.ChunkProviderMoon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

public class WorldProviderMoon extends WorldProvider {
   public WorldProviderMoon() {
   }

   public void func_76572_b() {
      this.field_76578_c = new WorldChunkManagerDim(ModBiomes.MOON);
      this.field_76574_g = ModDimensions.MOON_ID;
      this.field_76576_e = false;
      if (this.field_76579_a.field_72995_K) {
         this.setSkyRenderer(new SkyRendererMoon());
      }
   }

   public IChunkProvider func_76555_c() {
      return new ChunkProviderMoon(this.field_76579_a, this.field_76579_a.func_72905_C());
   }

   public static float cycle(long time, float partialTicks) {
      return ((float)time + partialTicks - 6000.0F) / 24000.0F - 0.5F;
   }

   public float func_76563_a(long time, float partialTicks) {
      return 1.0F - cycle(time, partialTicks) / 8.0F % 1.0F;
   }

   public float getSunBrightnessFactor(float partialTicks) {
      float angle = 1.0F - this.func_76563_a(this.field_76579_a.func_72820_D(), partialTicks);
      return MathHelper.func_76131_a(1.0F - (MathHelper.func_76134_b((angle + 0.5F) * (float) Math.PI * 2.0F) * 1.5F + 1.0F), 0.0F, 1.0F);
   }

   @SideOnly(Side.CLIENT)
   public float getSunBrightness(float partialTicks) {
      return this.getSunBrightnessFactor(partialTicks);
   }

   @SideOnly(Side.CLIENT)
   public float[] func_76560_a(float f, float f1) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 func_76562_b(float angle, float partialTicks) {
      return Vec3.func_72443_a(0.0, 0.0, 0.0);
   }

   public double getMovementFactor() {
      return 1.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_76561_g() {
      return false;
   }

   public boolean func_76567_e() {
      return false;
   }

   public boolean func_76569_d() {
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
   public float func_76571_f() {
      return super.func_76571_f();
   }

   public boolean canMineBlock(EntityPlayer player, int x, int y, int z) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getSkyColor(Entity cameraEntity, float partialTicks) {
      return Vec3.func_72443_a(0.0, 0.0, 0.0);
   }

   public boolean func_76566_a(int x, int z) {
      return this.field_76579_a.func_147474_b(x, z).func_149688_o().func_76230_c();
   }

   public int func_76557_i() {
      return 100;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_76568_b(int x, int z) {
      return super.func_76568_b(x, z);
   }

   public String func_80007_l() {
      return "The Moon";
   }
}
