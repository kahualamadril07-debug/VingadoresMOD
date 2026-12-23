package com.fiskmods.heroes.common.block;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.Item;

public class BlockLunarRock extends Block {
   public BlockLunarRock() {
      super(Material.rock);
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return Item.getItemFromBlock(ModBlocks.cobbledLunarRock);
   }
}
