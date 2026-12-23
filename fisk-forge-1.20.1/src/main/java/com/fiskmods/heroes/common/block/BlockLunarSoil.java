package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockRandomized;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockFalling;

public class BlockLunarSoil extends BlockFalling {
   public BlockLunarSoil() {
      this.setStepSound(Block.soundTypeGravel);
      this.setHarvestLevel("shovel", 0);
   }

   public int getRenderType() {
      return RenderBlockRandomized.RENDER_ID;
   }
}
