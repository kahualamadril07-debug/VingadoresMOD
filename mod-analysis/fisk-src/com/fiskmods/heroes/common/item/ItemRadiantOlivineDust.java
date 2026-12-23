package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.BlockRadiantOlivineSmear;
import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemRadiantOlivineDust extends Item {
   public ItemRadiantOlivineDust() {
   }

   public boolean func_77648_a(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      if (side < 1) {
         return false;
      }

      if (world.func_147439_a(x, y, z) != Blocks.field_150431_aC) {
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

         if (!world.func_147437_c(x, y, z) && !(world.func_147439_a(x, y, z) instanceof BlockRadiantOlivineSmear)) {
            return false;
         }
      }

      if (!player.func_82247_a(x, y, z, side, stack)) {
         return false;
      }

      Block newBlock = side == 1 ? ModBlocks.radiantOlivineDust2 : ModBlocks.radiantOlivineDust;
      if (newBlock.func_149707_d(world, x, y, z, side)) {
         Block block = world.func_147439_a(x, y, z);
         int i = side > 1 ? 1 << side - 2 : 0;
         if (block instanceof BlockRadiantOlivineSmear) {
            int metadata = world.func_72805_g(x, y, z);
            if (side == 1) {
               if (block != newBlock) {
                  stack.field_77994_a--;
                  world.func_147465_d(x, y, z, newBlock, metadata, 3);
               }
            } else if ((metadata & i) == 0) {
               stack.field_77994_a--;
               world.func_72921_c(x, y, z, metadata | i, 3);
            }
         } else {
            stack.field_77994_a--;
            world.func_147465_d(x, y, z, newBlock, i, 3);
         }
      }

      return true;
   }
}
