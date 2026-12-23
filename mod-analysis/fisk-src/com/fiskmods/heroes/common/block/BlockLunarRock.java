package com.fiskmods.heroes.common.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;

public class BlockLunarRock extends Block {
   public BlockLunarRock() {
      super(Material.field_151576_e);
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return Item.func_150898_a(ModBlocks.cobbledLunarRock);
   }
}
