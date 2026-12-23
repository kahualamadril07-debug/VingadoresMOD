package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;

public class BlockTutridiumStone extends BlockSH {
   private Random rand = new Random();

   public BlockTutridiumStone() {
      super(Material.field_151576_e);
      this.func_149711_c(1.5F);
      this.func_149752_b(10.0F);
   }

   protected boolean func_149700_E() {
      return true;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return rand.nextInt(20) <= fortune ? ModItems.tutridiumGem : Blocks.field_150348_b.func_149650_a(metadata, rand, fortune);
   }

   public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
      return this.rand.nextInt(3) > 0 ? 1 : 0;
   }
}
