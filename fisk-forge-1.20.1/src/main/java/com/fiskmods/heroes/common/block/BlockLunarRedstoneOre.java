package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockLunarRedstoneOre extends Block {
   private boolean isLit;
   private Random rand = new Random();

   public BlockLunarRedstoneOre(boolean lit) {
      super(Material.rock);
      this.setHarvestLevel("pickaxe", 1);
      if (lit) {
         this.setTickRandomly(true);
      }

      this.isLit = lit;
   }

   public int tickRate(Level world) {
      return 30;
   }

   public void onBlockClicked(Level world, int x, int y, int z, Player player) {
      this.lightUp(world, x, y, z);
      super.onBlockClicked(world, x, y, z, player);
   }

   public void onEntityWalking(Level world, int x, int y, int z, Entity entity) {
      this.lightUp(world, x, y, z);
      super.onEntityWalking(world, x, y, z, entity);
   }

   public boolean onBlockActivated(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      this.lightUp(world, x, y, z);
      return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
   }

   private void lightUp(Level world, int x, int y, int z) {
      this.spawnParticles(world, x, y, z);
      if (this == ModBlocks.lunarRedstoneOre) {
         world.setBlock(x, y, z, ModBlocks.litLunarRedstoneOre);
      }
   }

   public void updateTick(Level world, int x, int y, int z, Random rand) {
      if (this == ModBlocks.litLunarRedstoneOre) {
         world.setBlock(x, y, z, ModBlocks.lunarRedstoneOre);
      }
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return Items.redstone;
   }

   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(ModBlocks.lunarRedstoneOre);
   }

   public int quantityDroppedWithBonus(int fortune, Random rand) {
      return this.quantityDropped(rand) + rand.nextInt(fortune + 1);
   }

   public int quantityDropped(Random p_149745_1_) {
      return 4 + p_149745_1_.nextInt(2);
   }

   public int getExpDrop(BlockGetter world, int metadata, int fortune) {
      return this.getItemDropped(metadata, this.rand, fortune) != Item.getItemFromBlock(this) ? 1 + this.rand.nextInt(5) : 0;
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(Level world, int x, int y, int z, Random rand) {
      if (this.isLit) {
         this.spawnParticles(world, x, y, z);
      }
   }

   private void spawnParticles(Level world, int x, int y, int z) {
      double d = 0.0625;

      for (int l = 0; l < 6; l++) {
         double x1 = x + world.rand.nextFloat();
         double y1 = y + world.rand.nextFloat();
         double z1 = z + world.rand.nextFloat();
         if (l == 0 && !world.getBlock(x, y + 1, z).isOpaqueCube()) {
            y1 = y + 1 + d;
         }

         if (l == 1 && !world.getBlock(x, y - 1, z).isOpaqueCube()) {
            y1 = y + 0 - d;
         }

         if (l == 2 && !world.getBlock(x, y, z + 1).isOpaqueCube()) {
            z1 = z + 1 + d;
         }

         if (l == 3 && !world.getBlock(x, y, z - 1).isOpaqueCube()) {
            z1 = z + 0 - d;
         }

         if (l == 4 && !world.getBlock(x + 1, y, z).isOpaqueCube()) {
            x1 = x + 1 + d;
         }

         if (l == 5 && !world.getBlock(x - 1, y, z).isOpaqueCube()) {
            x1 = x + 0 - d;
         }

         if (x1 < x || x1 > x + 1 || y1 < 0.0 || y1 > y + 1 || z1 < z || z1 > z + 1) {
            world.spawnParticle("reddust", x1, y1, z1, 0.0, 0.0, 0.0);
         }
      }
   }

   protected ItemStack createStackedBlock(int metadata) {
      return new ItemStack(ModBlocks.lunarRedstoneOre);
   }

   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("fiskheroes:lunar_redstone_ore");
   }
}
