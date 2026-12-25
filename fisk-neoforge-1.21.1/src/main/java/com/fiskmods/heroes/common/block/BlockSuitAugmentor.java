package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;

/** Port fiel de BlockSuitAugmentor (1.7.10). GUI 8 fiel na fase 3. */
public class BlockSuitAugmentor extends Block {
   public BlockSuitAugmentor() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitAugmentor(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, Material.SOUND_STONE));
   }
}
