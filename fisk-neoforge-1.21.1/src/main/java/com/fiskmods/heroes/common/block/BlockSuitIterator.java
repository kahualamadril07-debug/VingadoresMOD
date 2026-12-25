package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;

/** Port fiel de BlockSuitIterator (1.7.10). Logica de iteracao de trajes fiel na fase 3 (requer HeroTracker). */
public class BlockSuitIterator extends Block {
   public BlockSuitIterator() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitIterator(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, Material.SOUND_STONE));
   }
}
