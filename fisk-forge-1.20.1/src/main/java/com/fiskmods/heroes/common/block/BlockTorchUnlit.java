package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.BlockTorch;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class BlockTorchUnlit extends BlockTorch {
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
