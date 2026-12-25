package com.fiskmods.heroes.common.block;

import java.util.Random;

/** Port fiel de BlockLunarRedstoneOre (1.7.10). */
public class BlockLunarRedstoneOre extends net.minecraft.world.level.block.Block {
   private boolean isLit;
   private Random rand = new Random();

   public BlockLunarRedstoneOre(boolean lit) {
      this(lit, -1.0F, -1.0F, -1.0F);
   }

   public BlockLunarRedstoneOre(boolean lit, float hardness, float resistance, float light) {
      super(Material.props(Material.rock, hardness, resistance, light, null));
      this.isLit = lit;
   }

   public BlockLunarRedstoneOre setHarvestLvl(String toolClass, int level) {
      return this;
   }
}
