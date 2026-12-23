package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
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
   public void animateTick(Level world, int x, int y, int z, Random random) {
   }

   protected ItemStack createStackedBlock(int metadata) {
      return new ItemStack(Blocks.torch);
   }

   public ItemStack getPickBlock(MovingObjectPosition target, Level world, int x, int y, int z, Player player) {
      return new ItemStack(Blocks.torch);
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return Item.getItemFromBlock(Blocks.torch);
   }

   public Item getItem(Level world, int x, int y, int z) {
      return Item.getItemFromBlock(Blocks.torch);
   }
}
