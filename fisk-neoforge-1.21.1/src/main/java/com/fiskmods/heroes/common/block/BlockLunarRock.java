package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.block.ModBlocks;
import java.util.Random;
import net.minecraft.world.item.Item;

/** Port fiel de BlockLunarRock (1.7.10): dropa cobbledLunarRock. */
public class BlockLunarRock extends net.minecraft.world.level.block.Block {
   public BlockLunarRock() {
      this(-1.0F, -1.0F);
   }

   public BlockLunarRock(float hardness, float resistance) {
      super(Material.props(Material.rock, hardness, resistance, -1.0F, null));
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return ModBlocks.cobbledLunarRock.asItem();
   }
}
