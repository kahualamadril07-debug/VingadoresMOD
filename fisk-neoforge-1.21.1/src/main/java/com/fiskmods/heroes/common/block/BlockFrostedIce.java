package com.fiskmods.heroes.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockFrostedIce (1.7.10). BlockIce -> IceBlock 1.21.1.
 * Logica de derretimento por estagios (0..3) fiel ao original.
 */
public class BlockFrostedIce extends IceBlock {
   public BlockFrostedIce() {
      this(-1.0F);
   }

   public BlockFrostedIce(float hardness) {
      super(Material.props(Material.ice, hardness, -1.0F, -1.0F, SoundType.GLASS));
   }

   protected boolean func_149700_E() {
      return false;
   }

   public int getNeighboringIce(Level world, BlockPos pos) {
      int i = 0;
      for (Direction dir : Direction.values()) {
         if (world.getBlockState(pos.relative(dir)).getBlock() == this) {
            if (++i >= 4) {
               return i;
            }
         }
      }
      return i;
   }

   protected void tryMelt(Level world, BlockPos pos, RandomSource rand, boolean cascade) {
      BlockState state = world.getBlockState(pos);
      int metadata = state.getOptionalValue(FROST).orElse(0);
      if (metadata < 3) {
         world.setBlock(pos, state.setValue(FROST, metadata + 1), 2);
         world.scheduleTick(pos, this, 20 + rand.nextInt(21));
      } else {
         this.meltIntoWater(world, pos);
         if (cascade) {
            for (Direction dir : Direction.values()) {
               BlockPos p = pos.relative(dir);
               if (world.getBlockState(p).getBlock() == this) {
                  this.tryMelt(world, p, rand, false);
               }
            }
         }
      }
   }

   protected void meltIntoWater(Level world, BlockPos pos) {
      if (world.dimensionType().ultraWarm()) {
         world.removeBlock(pos, false);
      } else {
         BlockState state = world.getBlockState(pos);
         dropResources(state, world, pos);
         world.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
         for (Direction dir : Direction.values()) {
            BlockPos p = pos.relative(dir);
            if (world.getBlockState(p).getBlock() == ModBlocks.iceLayer
               && world.getBlockState(p).getOptionalValue(LAYER_DIR).orElse(-1) == dir.ordinal()) {
               world.removeBlock(p, false);
            }
         }
      }
   }

   // fiel: properties FROST (0..3) e LAYER_DIR do iceLayer (registradas nas classes)
   public static final net.minecraft.world.level.block.state.properties.IntegerProperty FROST =
      net.minecraft.world.level.block.state.properties.IntegerProperty.create("frost", 0, 3);
   public static final net.minecraft.world.level.block.state.properties.IntegerProperty LAYER_DIR =
      net.minecraft.world.level.block.state.properties.IntegerProperty.create("layer_dir", 0, 5);
}
