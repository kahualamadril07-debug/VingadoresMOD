package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLunarRedstoneOre extends Block {
   private boolean isLit;
   private Random rand = new Random();

   public BlockLunarRedstoneOre(boolean lit) {
      super(Material.field_151576_e);
      this.setHarvestLevel("pickaxe", 1);
      if (lit) {
         this.func_149675_a(true);
      }

      this.isLit = lit;
   }

   public int func_149738_a(World world) {
      return 30;
   }

   public void func_149699_a(World world, int x, int y, int z, EntityPlayer player) {
      this.lightUp(world, x, y, z);
      super.func_149699_a(world, x, y, z, player);
   }

   public void func_149724_b(World world, int x, int y, int z, Entity entity) {
      this.lightUp(world, x, y, z);
      super.func_149724_b(world, x, y, z, entity);
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      this.lightUp(world, x, y, z);
      return super.func_149727_a(world, x, y, z, player, side, hitX, hitY, hitZ);
   }

   private void lightUp(World world, int x, int y, int z) {
      this.spawnParticles(world, x, y, z);
      if (this == ModBlocks.lunarRedstoneOre) {
         world.func_147449_b(x, y, z, ModBlocks.litLunarRedstoneOre);
      }
   }

   public void func_149674_a(World world, int x, int y, int z, Random rand) {
      if (this == ModBlocks.litLunarRedstoneOre) {
         world.func_147449_b(x, y, z, ModBlocks.lunarRedstoneOre);
      }
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return Items.field_151137_ax;
   }

   public Item func_149694_d(World world, int x, int y, int z) {
      return Item.func_150898_a(ModBlocks.lunarRedstoneOre);
   }

   public int func_149679_a(int fortune, Random rand) {
      return this.func_149745_a(rand) + rand.nextInt(fortune + 1);
   }

   public int func_149745_a(Random p_149745_1_) {
      return 4 + p_149745_1_.nextInt(2);
   }

   public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
      return this.func_149650_a(metadata, this.rand, fortune) != Item.func_150898_a(this) ? 1 + this.rand.nextInt(5) : 0;
   }

   @SideOnly(Side.CLIENT)
   public void func_149734_b(World world, int x, int y, int z, Random rand) {
      if (this.isLit) {
         this.spawnParticles(world, x, y, z);
      }
   }

   private void spawnParticles(World world, int x, int y, int z) {
      double d = 0.0625;

      for (int l = 0; l < 6; l++) {
         double x1 = x + world.field_73012_v.nextFloat();
         double y1 = y + world.field_73012_v.nextFloat();
         double z1 = z + world.field_73012_v.nextFloat();
         if (l == 0 && !world.func_147439_a(x, y + 1, z).func_149662_c()) {
            y1 = y + 1 + d;
         }

         if (l == 1 && !world.func_147439_a(x, y - 1, z).func_149662_c()) {
            y1 = y + 0 - d;
         }

         if (l == 2 && !world.func_147439_a(x, y, z + 1).func_149662_c()) {
            z1 = z + 1 + d;
         }

         if (l == 3 && !world.func_147439_a(x, y, z - 1).func_149662_c()) {
            z1 = z + 0 - d;
         }

         if (l == 4 && !world.func_147439_a(x + 1, y, z).func_149662_c()) {
            x1 = x + 1 + d;
         }

         if (l == 5 && !world.func_147439_a(x - 1, y, z).func_149662_c()) {
            x1 = x + 0 - d;
         }

         if (x1 < x || x1 > x + 1 || y1 < 0.0 || y1 > y + 1 || z1 < z || z1 > z + 1) {
            world.func_72869_a("reddust", x1, y1, z1, 0.0, 0.0, 0.0);
         }
      }
   }

   protected ItemStack func_149644_j(int metadata) {
      return new ItemStack(ModBlocks.lunarRedstoneOre);
   }

   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a("fiskheroes:lunar_redstone_ore");
   }
}
