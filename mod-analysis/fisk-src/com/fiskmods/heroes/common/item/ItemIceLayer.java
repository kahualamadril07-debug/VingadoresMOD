package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemIceLayer extends ItemBlock {
   public ItemIceLayer(Block block) {
      super(block);
   }

   public boolean func_77648_a(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      if (stack.field_77994_a == 0) {
         return false;
      }

      if (!player.func_82247_a(x, y, z, side, stack)) {
         return false;
      }

      Block block = world.func_147439_a(x, y, z);
      if (block == ModBlocks.iceLayer) {
         TileEntityIceLayer tile = (TileEntityIceLayer)world.func_147438_o(x, y, z);
         if (tile != null && tile.thickness < 64 && world.func_72855_b(this.field_150939_a.func_149668_a(world, x, y, z)) && !player.func_70093_af()) {
            world.func_72908_a(
               x + 0.5F,
               y + 0.5F,
               z + 0.5F,
               this.field_150939_a.field_149762_H.func_150496_b(),
               (this.field_150939_a.field_149762_H.func_150497_c() + 1.0F) / 2.0F,
               this.field_150939_a.field_149762_H.func_150494_d() * 0.8F
            );
            tile.setThickness(tile.thickness + 4);
            stack.field_77994_a--;
            return true;
         }
      }

      if (block != Blocks.field_150395_bd && block != Blocks.field_150329_H && block != Blocks.field_150330_I && !block.isReplaceable(world, x, y, z)) {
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

      if (stack.field_77994_a == 0) {
         return false;
      }

      if (!player.func_82247_a(x, y, z, side, stack)) {
         return false;
      }

      if (y == 255 && this.field_150939_a.func_149688_o().func_76220_a()) {
         return false;
      }

      if (world.func_147472_a(this.field_150939_a, x, y, z, false, side, player, stack)) {
         int j1 = this.field_150939_a.func_149660_a(world, x, y, z, side, hitX, hitY, hitZ, side);
         if (this.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, j1)) {
            TileEntityIceLayer tile = (TileEntityIceLayer)world.func_147438_o(x, y, z);
            if (tile != null) {
               tile.thickness = 4;
            }

            world.func_72908_a(
               x + 0.5F,
               y + 0.5F,
               z + 0.5F,
               this.field_150939_a.field_149762_H.func_150496_b(),
               (this.field_150939_a.field_149762_H.func_150497_c() + 1.0F) / 2.0F,
               this.field_150939_a.field_149762_H.func_150494_d() * 0.8F
            );
            stack.field_77994_a--;
         }

         return true;
      } else {
         return false;
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
      Block block = world.func_147439_a(x, y, z);
      int metadata = world.func_72805_g(x, y, z);
      if (block == ModBlocks.iceLayer) {
         TileEntityIceLayer tile = (TileEntityIceLayer)world.func_147438_o(x, y, z);
         if (tile != null && tile.thickness < 64) {
            return true;
         }
      }

      return super.func_150936_a(world, x, y, z, side, player, stack);
   }
}
