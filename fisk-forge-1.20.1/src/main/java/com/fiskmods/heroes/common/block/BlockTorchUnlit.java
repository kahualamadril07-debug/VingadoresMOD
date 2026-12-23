package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class BlockTorchUnlit extends TorchBlock {
   public BlockTorchUnlit() {
   }

   @SideOnly(Side.CLIENT)
   public void randomDisplayTick(Level world, int x, int y, int z, Random rand) {
   }

   protected ItemStack createStackedBlock(int metadata) {
      return new ItemStack(Blocks.torch);
   }

   public ItemStack getPickBlock(MovingObjectPosition target, Level world, int x, int y, int z, Player player) {
      return new ItemStack(Blocks.torch);
   }

   public Item getItemDropped(int metadata, Random rand, int fortune) {
      return Item.getItemFromBlock(Blocks.torch);
   }

   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(Blocks.torch);
   }
}
