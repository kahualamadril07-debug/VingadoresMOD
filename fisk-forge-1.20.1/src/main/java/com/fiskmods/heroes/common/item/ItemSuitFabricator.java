package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ItemSuitFabricator extends BlockItem {
   public ItemSuitFabricator(Block block) {
      super(block);
   }

   public boolean onItemUse(ItemStack stack, Player player, Level world, int x, int y, int z, int side, float f, float f1, float f2) {
      if (world.isRemote) {
         return true;
      }

      Block block = world.getBlock(x, y, z);
      if (block == Blocks.snow_layer && (world.getBlockMetadata(x, y, z) & 7) < 1) {
         side = 1;
      } else if (!this.canReplaceAt(world, x, y, z)) {
         ForgeDirection dir = ForgeDirection.getOrientation(side);
         x += dir.offsetX;
         y += dir.offsetY;
         z += dir.offsetZ;
      }

      int dir = Mth.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5) & 3;
      int x1 = BlockSuitFabricator.DIRECTIONS[dir][0];
      int z1 = BlockSuitFabricator.DIRECTIONS[dir][1];
      int y1 = 0;
      int i = 0;
      if (Math.abs(player.posX - x) < 2.0 && Math.abs(player.posZ - z) < 2.0) {
         double d0 = player.posY + 1.82 - player.yOffset;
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
         if (player.canPlayerEdit(x, y, z, side, stack)
            && player.canPlayerEdit(x + x1, y + y1, z + z1, side, stack)
            && this.canReplaceAt(world, x, y, z)
            && this.canReplaceAt(world, x + x1, y + y1, z + z1)) {
            int meta = dir | i * 4;
            world.setBlock(x, y, z, this.blockInstance, meta, 3);
            if (world.getBlock(x, y, z) == this.blockInstance) {
               world.setBlock(x + x1, y + y1, z + z1, this.blockInstance, meta | 8, 3);
            }

            stack.stackSize--;
            world.playSoundEffect(
               x + 0.5,
               y + 0.5,
               z + 0.5,
               this.blockInstance.stepSound.getPlaceSound(),
               (this.blockInstance.stepSound.getVolume() + 1.0F) / 2.0F,
               this.blockInstance.stepSound.getFrequency() * 0.8F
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

   private boolean canReplaceAt(Level world, int x, int y, int z) {
      Block block = world.getBlock(x, y, z);
      return block == Blocks.vine || block == Blocks.tallgrass || block == Blocks.deadbush || block.isReplaceable(world, x, y, z);
   }
}
