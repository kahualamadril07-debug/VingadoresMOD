package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

public class ItemIceLayer extends BlockItem {
   public ItemIceLayer(Block block) {
      super(block);
   }

   public boolean onItemUse(ItemStack stack, Player player, Level world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      if (stack.stackSize == 0) {
         return false;
      }

      if (!player.canPlayerEdit(x, y, z, side, stack)) {
         return false;
      }

      Block block = world.getBlock(x, y, z);
      if (block == ModBlocks.iceLayer) {
         TileEntityIceLayer tile = (TileEntityIceLayer)world.getTileEntity(x, y, z);
         if (tile != null && tile.thickness < 64 && world.checkNoEntityCollision(this.blockInstance.getCollisionBoundingBoxFromPool(world, x, y, z)) && !player.isSneaking()) {
            world.playSoundEffect(
               x + 0.5F,
               y + 0.5F,
               z + 0.5F,
               this.blockInstance.stepSound.getPlaceSound(),
               (this.blockInstance.stepSound.getVolume() + 1.0F) / 2.0F,
               this.blockInstance.stepSound.getFrequency() * 0.8F
            );
            tile.setThickness(tile.thickness + 4);
            stack.stackSize--;
            return true;
         }
      }

      if (block != Blocks.vine && block != Blocks.tallgrass && block != Blocks.deadbush && !block.isReplaceable(world, x, y, z)) {
         if (side == 0) {
            y--;
         }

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
      }

      if (stack.stackSize == 0) {
         return false;
      }

      if (!player.canPlayerEdit(x, y, z, side, stack)) {
         return false;
      }

      if (y == 255 && this.blockInstance.getMaterial().isSolid()) {
         return false;
      }

      if (world.canPlaceEntityOnSide(this.blockInstance, x, y, z, false, side, player, stack)) {
         int j1 = this.blockInstance.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, side);
         if (this.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, j1)) {
            TileEntityIceLayer tile = (TileEntityIceLayer)world.getTileEntity(x, y, z);
            if (tile != null) {
               tile.thickness = 4;
            }

            world.playSoundEffect(
               x + 0.5F,
               y + 0.5F,
               z + 0.5F,
               this.blockInstance.stepSound.getPlaceSound(),
               (this.blockInstance.stepSound.getVolume() + 1.0F) / 2.0F,
               this.blockInstance.stepSound.getFrequency() * 0.8F
            );
            stack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean func_150936_a(Level world, int x, int y, int z, int side, Player player, ItemStack stack) {
      Block block = world.getBlock(x, y, z);
      int metadata = world.getBlockMetadata(x, y, z);
      if (block == ModBlocks.iceLayer) {
         TileEntityIceLayer tile = (TileEntityIceLayer)world.getTileEntity(x, y, z);
         if (tile != null && tile.thickness < 64) {
            return true;
         }
      }

      return super.func_150936_a(world, x, y, z, side, player, stack);
   }
}
