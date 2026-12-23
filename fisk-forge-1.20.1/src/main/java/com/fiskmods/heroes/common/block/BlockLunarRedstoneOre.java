package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockLunarRedstoneOre extends Block {
   private boolean isLit;
   private Random random = new Random();

   public BlockLunarRedstoneOre(boolean lit) {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.rock));
      this.setHarvestLevel("pickaxe", 1);
      if (lit) {
         this.setTickRandomly(true);
      }

      this.isLit = lit;
   }

   public int getTickSpeed(Level world) {
      return 30;
   }

   public void attack(Level world, int x, int y, int z, Player player) {
      this.lightUp(world, x, y, z);
      super.attack(world, x, y, z, player);
   }

   public void stepOn(Level world, int x, int y, int z, Entity entity) {
      this.lightUp(world, x, y, z);
      super.stepOn(world, x, y, z, entity);
   }

   public boolean use(Level world, int x, int y, int z, Player player, int side, float hitX, float hitY, float hitZ) {
      this.lightUp(world, x, y, z);
      return super.use(world, x, y, z, player, side, hitX, hitY, hitZ);
   }

   private void lightUp(Level world, int x, int y, int z) {
      this.spawnParticles(world, x, y, z);
      if (this == ModBlocks.lunarRedstoneOre) {
         world.setBlock(x, y, z, ModBlocks.litLunarRedstoneOre);
      }
   }

   public void tick(Level world, int x, int y, int z, Random random) {
      if (this == ModBlocks.litLunarRedstoneOre) {
         world.setBlock(x, y, z, ModBlocks.lunarRedstoneOre);
      }
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return Items.redstone;
   }

   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(ModBlocks.lunarRedstoneOre);
   }

   public int quantityDroppedWithBonus(int fortune, Random random) {
      return this.quantityDropped(random) + random.nextInt(fortune + 1);
   }

   public int quantityDropped(Random p_149745_1_) {
      return 4 + p_149745_1_.nextInt(2);
   }

   public int getExpDrop(BlockGetter world, int metadata, int fortune) {
      return this.getCloneItemStack(metadata, this.random, fortune) != Item.getItemFromBlock(this) ? 1 + this.random.nextInt(5) : 0;
   }

   @SideOnly(Side.CLIENT)
   public void animateTick(Level world, int x, int y, int z, Random random) {
      if (this.isLit) {
         this.spawnParticles(world, x, y, z);
      }
   }

   private void spawnParticles(Level world, int x, int y, int z) {
      double d = 0.0625;

      for (int l = 0; l < 6; l++) {
         double x1 = x + world.random.nextFloat();
         double y1 = y + world.random.nextFloat();
         double z1 = z + world.random.nextFloat();
         if (l == 0 && !world.getBlockState(x, y + 1, z).canOcclude()) {
            y1 = y + 1 + d;
         }

         if (l == 1 && !world.getBlockState(x, y - 1, z).canOcclude()) {
            y1 = y + 0 - d;
         }

         if (l == 2 && !world.getBlockState(x, y, z + 1).canOcclude()) {
            z1 = z + 1 + d;
         }

         if (l == 3 && !world.getBlockState(x, y, z - 1).canOcclude()) {
            z1 = z + 0 - d;
         }

         if (l == 4 && !world.getBlockState(x + 1, y, z).canOcclude()) {
            x1 = x + 1 + d;
         }

         if (l == 5 && !world.getBlockState(x - 1, y, z).canOcclude()) {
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
