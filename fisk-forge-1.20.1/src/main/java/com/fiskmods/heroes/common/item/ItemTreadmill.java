package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public class ItemTreadmill extends BlockItem {
   public ItemTreadmill(Block block) {
      super(block);
   }

   public boolean onItemUse(ItemStack stack, Player player, Level world, int x, int y, int z, int side, float f, float f1, float f2) {
      if (world.isRemote) {
         return true;
      }

      if (side != 1) {
         return false;
      }

      y++;
      int i1 = Mth.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      byte b0 = 0;
      byte b1 = 0;
      if (i1 == 0) {
         b1 = 1;
      }

      if (i1 == 1) {
         b0 = -1;
      }

      if (i1 == 2) {
         b1 = -1;
      }

      if (i1 == 3) {
         b0 = 1;
      }

      if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x + b0, y, z + b1, side, stack)) {
         return false;
      }

      if (world.isAirBlock(x, y, z)
         && world.isAirBlock(x + b0, y, z + b1)
         && Level.doesBlockHaveSolidTopSurface(world, x, y - 1, z)
         && Level.doesBlockHaveSolidTopSurface(world, x + b0, y - 1, z + b1)) {
         world.setBlock(x, y, z, ModBlocks.treadmill, i1, 3);
         if (world.getBlock(x, y, z) == ModBlocks.treadmill) {
            world.setBlock(x + b0, y, z + b1, ModBlocks.treadmill, i1 + 8, 3);
         }

         stack.stackSize--;
         return true;
      } else {
         return false;
      }
   }
}
