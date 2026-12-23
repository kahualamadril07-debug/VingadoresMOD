package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.tileentity.IMultiTile;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SHTileHelper {
   public SHTileHelper() {
   }

   public static int[] getTileBaseOffsets(BlockEntity tile, int metadata) {
      return tile instanceof IMultiTile ? ((IMultiTile)tile).getBaseOffsets(metadata) : new int[3];
   }

   public static <T extends BlockEntity> T getTileBase(T tile) {
      int[] offsets = getTileBaseOffsets(tile, tile != null ? tile.getBlockMetadata() : 0);
      return (T)(offsets[0] == 0 && offsets[1] == 0 && offsets[2] == 0
         ? tile
         : tile.getWorld().getTileEntity(tile.xCoord + offsets[0], tile.yCoord + offsets[1], tile.zCoord + offsets[2]));
   }
}
