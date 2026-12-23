package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemSuitFabricator extends ItemBlock {
   public ItemSuitFabricator(Block block) {
      super(block);
   }

   public boolean func_77648_a(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float f, float f1, float f2) {
      if (world.field_72995_K) {
         return true;
      }

      Block block = world.func_147439_a(x, y, z);
      if (block == Blocks.field_150431_aC && (world.func_72805_g(x, y, z) & 7) < 1) {
         side = 1;
      } else if (!this.canReplaceAt(world, x, y, z)) {
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         x += dir.offsetX;
         y += dir.offsetY;
         z += dir.offsetZ;
      }

      int dir = MathHelper.func_76128_c(player.field_70177_z * 4.0F / 360.0F + 0.5) & 3;
      int x1 = BlockSuitFabricator.DIRECTIONS[dir][0];
      int z1 = BlockSuitFabricator.DIRECTIONS[dir][1];
      int y1 = 0;
      int i = 0;
      if (Math.abs(player.field_70165_t - x) < 2.0 && Math.abs(player.field_70161_v - z) < 2.0) {
         double d0 = player.field_70163_u + 1.82 - player.field_70129_M;
         if (d0 - y > 2.0 || y - d0 > 0.0) {
            i = 1;
            z1 = 0;
            x1 = 0;
            if (y + ++y1 >= 255) {
               return false;
            }
         }
      }

      while (i < 2) {
         if (player.func_82247_a(x, y, z, side, stack)
            && player.func_82247_a(x + x1, y + y1, z + z1, side, stack)
            && this.canReplaceAt(world, x, y, z)
            && this.canReplaceAt(world, x + x1, y + y1, z + z1)) {
            int meta = dir | i * 4;
            world.func_147465_d(x, y, z, this.field_150939_a, meta, 3);
            if (world.func_147439_a(x, y, z) == this.field_150939_a) {
               world.func_147465_d(x + x1, y + y1, z + z1, this.field_150939_a, meta | 8, 3);
            }

            stack.field_77994_a--;
            world.func_72908_a(
               x + 0.5,
               y + 0.5,
               z + 0.5,
               this.field_150939_a.field_149762_H.func_150496_b(),
               (this.field_150939_a.field_149762_H.func_150497_c() + 1.0F) / 2.0F,
               this.field_150939_a.field_149762_H.func_150494_d() * 0.8F
            );
            return true;
         }

         z1 = 0;
         x1 = 0;
         if (y + ++y1 >= 255) {
            return false;
         }

         i++;
      }

      return false;
   }

   private boolean canReplaceAt(World world, int x, int y, int z) {
      Block block = world.func_147439_a(x, y, z);
      return block == Blocks.field_150395_bd || block == Blocks.field_150329_H || block == Blocks.field_150330_I || block.isReplaceable(world, x, y, z);
   }
}
