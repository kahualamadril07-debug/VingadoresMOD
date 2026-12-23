package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemTreadmill extends ItemBlock {
   public ItemTreadmill(Block block) {
      super(block);
   }

   public boolean func_77648_a(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float f, float f1, float f2) {
      if (world.field_72995_K) {
         return true;
      }

      if (side != 1) {
         return false;
      }

      y++;
      int i1 = MathHelper.func_76128_c(player.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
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

      if (!player.func_82247_a(x, y, z, side, stack) || !player.func_82247_a(x + b0, y, z + b1, side, stack)) {
         return false;
      }

      if (world.func_147437_c(x, y, z)
         && world.func_147437_c(x + b0, y, z + b1)
         && World.func_147466_a(world, x, y - 1, z)
         && World.func_147466_a(world, x + b0, y - 1, z + b1)) {
         world.func_147465_d(x, y, z, ModBlocks.treadmill, i1, 3);
         if (world.func_147439_a(x, y, z) == ModBlocks.treadmill) {
            world.func_147465_d(x + b0, y, z + b1, ModBlocks.treadmill, i1 + 8, 3);
         }

         stack.field_77994_a--;
         return true;
      } else {
         return false;
      }
   }
}
