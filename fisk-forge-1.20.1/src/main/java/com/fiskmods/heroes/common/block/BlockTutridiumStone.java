package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.Random;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;

public class BlockTutridiumStone extends BlockSH {
   private Random rand = new Random();

   public BlockTutridiumStone() {
      super(Material.rock);
      this.setHardness(1.5F);
      this.setResistance(10.0F);
   }

   protected boolean canSilkHarvest() {
      return true;
   }

   public Item getCloneItemStack(int metadata, Random rand, int fortune) {
      return rand.nextInt(20) <= fortune ? ModItems.tutridiumGem : Blocks.stone.getCloneItemStack(metadata, rand, fortune);
   }

   public int getExpDrop(BlockGetter world, int metadata, int fortune) {
      return this.rand.nextInt(3) > 0 ? 1 : 0;
   }
}
