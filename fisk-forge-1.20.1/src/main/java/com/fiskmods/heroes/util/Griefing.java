package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.GriefRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public interface Griefing {
   int ICEL = 1;
   int FROST = 2;
   int ICE = 4;
   int SMELT = 8;
   int TEMP = 3;
   int ICES = 7;
   int ALL = 15;

   static void melt(Level world, int x, int y, int z, int flags) {
      if (!world.isRemote) {
         Block block = world.getBlock(x, y, z);
         if ((flags & 1) != 0 && block == ModBlocks.iceLayer) {
            world.setBlockToAir(x, y, z);
         } else if ((flags & 2) != 0 && block == ModBlocks.frostedIce) {
            block.updateTick(world, x, y, z, world.rand);
         } else if ((flags & 4) != 0 && block == Blocks.ice) {
            if (world.provider.isHellWorld) {
               world.setBlockToAir(x, y, z);
            } else {
               world.setBlock(x, y, z, Blocks.water);
            }
         } else if ((flags & 8) != 0) {
            BlockStack stack = SHHelper.getSmeltingResult(block, world.getBlockMetadata(x, y, z));
            if (stack != null) {
               world.setBlock(x, y, z, stack.block, stack.metadata, 3);
            }
         }
      }
   }

   static void melt(Level world, MovingObjectPosition mop, GriefRules rule, int griefFlags, int flags) {
      melt(world, mop.blockX, mop.blockY, mop.blockZ, rule.get() ? griefFlags : flags);
   }
}
