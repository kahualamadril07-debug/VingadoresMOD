package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.GriefRules;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public interface Griefing {
   int ICEL = 1;
   int FROST = 2;
   int ICE = 4;
   int SMELT = 8;
   int TEMP = 3;
   int ICES = 7;
   int ALL = 15;

   static void melt(World world, int x, int y, int z, int flags) {
      if (!world.field_72995_K) {
         Block block = world.func_147439_a(x, y, z);
         if ((flags & 1) != 0 && block == ModBlocks.iceLayer) {
            world.func_147468_f(x, y, z);
         } else if ((flags & 2) != 0 && block == ModBlocks.frostedIce) {
            block.func_149674_a(world, x, y, z, world.field_73012_v);
         } else if ((flags & 4) != 0 && block == Blocks.field_150432_aD) {
            if (world.field_73011_w.field_76575_d) {
               world.func_147468_f(x, y, z);
            } else {
               world.func_147449_b(x, y, z, Blocks.field_150355_j);
            }
         } else if ((flags & 8) != 0) {
            BlockStack stack = SHHelper.getSmeltingResult(block, world.func_72805_g(x, y, z));
            if (stack != null) {
               world.func_147465_d(x, y, z, stack.block, stack.metadata, 3);
            }
         }
      }
   }

   static void melt(World world, MovingObjectPosition mop, GriefRules rule, int griefFlags, int flags) {
      melt(world, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, rule.get() ? griefFlags : flags);
   }
}
