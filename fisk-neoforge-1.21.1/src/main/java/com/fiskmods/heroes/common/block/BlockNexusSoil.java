package com.fiskmods.heroes.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockNexusSoil (1.7.10): pega fogo acima (comportamento original preservado;
 * som BLOCK_NEXUSSOIL_IGNITE chega com SHSounds na fase 4/6).
 */
public class BlockNexusSoil extends BlockSH {
   public BlockNexusSoil() {
      super(Material.ground);
   }

   public BlockNexusSoil(float hardness) {
      super(Material.ground, hardness);
   }

   // fiel ao randomDisplayTick/func_149734_b do original: ocasionalmente poe fogo acima
   public void randomDisplayTick(BlockState state, Level world, BlockPos pos, net.minecraft.util.RandomSource rand) {
      if (world.isClientSide && world.isEmptyBlock(pos.above())) {
         world.setBlockAndUpdate(pos.above(), Blocks.FIRE.defaultBlockState());
      }
   }
}
