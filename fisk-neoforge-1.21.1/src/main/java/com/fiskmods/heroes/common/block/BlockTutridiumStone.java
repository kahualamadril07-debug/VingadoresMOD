package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.Random;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;

/** Port fiel de BlockTutridiumStone (1.7.10). */
public class BlockTutridiumStone extends BlockSH {
   private Random rand = new Random();

   public BlockTutridiumStone() {
      super(Material.rock, 1.5F, 10.0F);
   }

   protected boolean func_149700_E() {
      return true;
   }

   // fiel a func_149650_a: 1/20 + fortune chance de dropar tutridiumGem, senao pedra
   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return rand.nextInt(20) <= fortune ? ModItems.tutridiumGem : Blocks.STONE.asItem();
   }

   public int getExpDrop(int fortune) {
      return this.rand.nextInt(3) > 0 ? 1 : 0;
   }
}
