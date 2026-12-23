package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.tileentity.IMultiTile;
import net.minecraft.tileentity.TileEntity;

public class SHTileHelper {
   public SHTileHelper() {
   }

   public static int[] getTileBaseOffsets(TileEntity tile, int metadata) {
      return tile instanceof IMultiTile ? ((IMultiTile)tile).getBaseOffsets(metadata) : new int[3];
   }

   public static <T extends TileEntity> T getTileBase(T tile) {
      int[] offsets = getTileBaseOffsets(tile, tile != null ? tile.func_145832_p() : 0);
      return (T)(offsets[0] == 0 && offsets[1] == 0 && offsets[2] == 0
         ? tile
         : tile.func_145831_w().func_147438_o(tile.field_145851_c + offsets[0], tile.field_145848_d + offsets[1], tile.field_145849_e + offsets[2]));
   }
}
