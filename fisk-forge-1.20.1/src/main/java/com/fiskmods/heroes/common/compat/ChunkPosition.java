package com.fiskmods.heroes.common.compat;

/** Port fiel da classe ChunkCoordinates (net.minecraft.world, 1.7.10) usada por ICommandSender. */
public class ChunkPosition {
   public final int posX;
   public final int posY;
   public final int posZ;

   public ChunkPosition(int x, int y, int z) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
   }
}
