package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.BlockRadiantOlivineSmear;
import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ItemRadiantOlivineDust extends Item {
   public ItemRadiantOlivineDust() {
   }

   public boolean onItemUse(ItemStack stack, Player player, Level world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      if (side < 1) {
         return false;
      }

      if (world.getBlock(x, y, z) != Blocks.snow_layer) {
         if (side == 1) {
            y++;
         }

         if (side == 2) {
            z--;
         }

         if (side == 3) {
            z++;
         }

         if (side == 4) {
            x--;
         }

         if (side == 5) {
            x++;
         }

         if (!world.isAirBlock(x, y, z) && !(world.getBlock(x, y, z) instanceof BlockRadiantOlivineSmear)) {
            return false;
         }
      }

      if (!player.canPlayerEdit(x, y, z, side, stack)) {
         return false;
      }

      Block newBlock = side == 1 ? ModBlocks.radiantOlivineDust2 : ModBlocks.radiantOlivineDust;
      if (newBlock.canPlaceBlockOnSide(world, x, y, z, side)) {
         Block block = world.getBlock(x, y, z);
         int i = side > 1 ? 1 << side - 2 : 0;
         if (block instanceof BlockRadiantOlivineSmear) {
            int metadata = world.getBlockMetadata(x, y, z);
            if (side == 1) {
               if (block != newBlock) {
                  stack.stackSize--;
                  world.setBlock(x, y, z, newBlock, metadata, 3);
               }
            } else if ((metadata & i) == 0) {
               stack.stackSize--;
               world.setBlockMetadataWithNotify(x, y, z, metadata | i, 3);
            }
         } else {
            stack.stackSize--;
            world.setBlock(x, y, z, newBlock, i, 3);
         }
      }

      return true;
   }
}
