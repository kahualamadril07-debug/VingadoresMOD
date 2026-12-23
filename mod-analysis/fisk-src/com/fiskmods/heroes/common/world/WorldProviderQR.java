package com.fiskmods.heroes.common.world;

import com.fiskmods.heroes.common.world.biome.ModBiomes;
import com.fiskmods.heroes.common.world.biome.WorldChunkManagerDim;
import com.fiskmods.heroes.common.world.chunk.ChunkProviderQR;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.IChunkProvider;

public class WorldProviderQR extends WorldProvider {
   public WorldProviderQR() {
   }

   public void func_76572_b() {
      this.field_76578_c = new WorldChunkManagerDim(ModBiomes.QUANTUM_REALM);
      this.field_76574_g = ModDimensions.QUANTUM_REALM_ID;
      this.field_76576_e = true;
   }

   public IChunkProvider func_76555_c() {
      return new ChunkProviderQR(this.field_76579_a, this.field_76579_a.func_72905_C());
   }

   @SideOnly(Side.CLIENT)
   public float[] func_76560_a(float f, float f1) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 func_76562_b(float f, float f1) {
      return Vec3.func_72443_a(0.2, 0.5, 0.3);
   }

   public double getMovementFactor() {
      return 1.0;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_76561_g() {
      return true;
   }

   public boolean func_76567_e() {
      return false;
   }

   public boolean func_76569_d() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public float func_76571_f() {
      return 8.0F;
   }

   public boolean canMineBlock(EntityPlayer player, int x, int y, int z) {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getSkyColor(Entity cameraEntity, float partialTicks) {
      return Vec3.func_72443_a(0.2, 0.25, 0.2);
   }

   public boolean func_76566_a(int x, int z) {
      return this.field_76579_a.func_147474_b(x, z).func_149688_o().func_76230_c();
   }

   public int func_76557_i() {
      return 128;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_76568_b(int x, int z) {
      return true;
   }

   public String func_80007_l() {
      return "Quantum Realm";
   }
}
