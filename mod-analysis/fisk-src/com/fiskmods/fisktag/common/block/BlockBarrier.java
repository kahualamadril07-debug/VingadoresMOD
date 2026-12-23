package com.fiskmods.fisktag.common.block;

import com.fiskmods.heroes.client.particle.SHParticleType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockBarrier extends Block {
   public BlockBarrier() {
      super(Material.field_151576_e);
      this.func_149713_g(0);
      this.func_149722_s();
      this.func_149752_b(6000000.0F);
      this.func_149649_H();
   }

   public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
      return true;
   }

   public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
      return false;
   }

   public boolean func_149686_d() {
      return false;
   }

   public int func_149645_b() {
      return -1;
   }

   public boolean func_149662_c() {
      return false;
   }

   public int func_149656_h() {
      return 2;
   }

   @SideOnly(Side.CLIENT)
   public void func_149734_b(World world, int x, int y, int z, Random rand) {
      ItemStack stack = Minecraft.func_71410_x().field_71439_g.func_70694_bm();
      if (stack != null && stack.func_77973_b() == Item.func_150898_a(this)) {
         SHParticleType.BARRIER.spawn(x + 0.5, y + 0.5, z + 0.5, 0.0, 0.0, 0.0);
      }
   }
}
