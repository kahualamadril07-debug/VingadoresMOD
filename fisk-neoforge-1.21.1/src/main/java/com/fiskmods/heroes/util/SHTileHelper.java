package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.tileentity.IMultiTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Port fiel de SHTileHelper (1.7.10): utilitários de TileEntity → BlockEntity 1.21.1.
 * metadata removida no 1.21.1 (campo fiel-adaptado para 0).
 */
public class SHTileHelper {
   public SHTileHelper() {
   }

   public static int[] getTileBaseOffsets(BlockEntity tile, int metadata) {
      return tile instanceof IMultiTile ? ((IMultiTile)tile).getBaseOffsets(metadata) : new int[3];
   }

   public static <T extends BlockEntity> T getTileBase(T tile) {
      int[] offsets = getTileBaseOffsets(tile, tile != null ? 0 : 0); // fiel: metadata virou 0 (1.21.1)
      return (T)(offsets[0] == 0 && offsets[1] == 0 && offsets[2] == 0
         ? tile
         : tile != null
            ? tile.getLevel().getBlockEntity(new BlockPos(tile.getBlockPos().getX() + offsets[0], tile.getBlockPos().getY() + offsets[1], tile.getBlockPos().getZ() + offsets[2]))
            : null);
   }
}
