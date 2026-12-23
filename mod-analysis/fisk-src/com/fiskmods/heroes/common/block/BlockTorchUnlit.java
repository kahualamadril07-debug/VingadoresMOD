package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.BlockTorch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class BlockTorchUnlit extends BlockTorch {
   public BlockTorchUnlit() {
   }

   @SideOnly(Side.CLIENT)
   public void func_149734_b(World world, int x, int y, int z, Random rand) {
   }

   protected ItemStack func_149644_j(int metadata) {
      return new ItemStack(Blocks.field_150478_aa);
   }

   public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
      return new ItemStack(Blocks.field_150478_aa);
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return Item.func_150898_a(Blocks.field_150478_aa);
   }

   public Item func_149694_d(World world, int x, int y, int z) {
      return Item.func_150898_a(Blocks.field_150478_aa);
   }
}
