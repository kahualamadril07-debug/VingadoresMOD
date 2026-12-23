package com.fiskmods.heroes.common.compat;

/** Port fiel do enum ForgeDirection (net.minecraftforge.common.util, 1.7.10). */
public enum ForgeDirection {
   DOWN(0, -1, 0),
   UP(0, 1, 0),
   NORTH(0, 0, -1),
   SOUTH(0, 0, 1),
   WEST(-1, 0, 0),
   EAST(1, 0, 0),
   UNKNOWN(0, 0, 0);

   public final int offsetX;
   public final int offsetY;
   public final int offsetZ;

   ForgeDirection(int x, int y, int z) {
      this.offsetX = x;
      this.offsetY = y;
      this.offsetZ = z;
   }

   public net.minecraft.core.Direction toVanilla() {
      switch (this) {
         case DOWN: return net.minecraft.core.Direction.DOWN;
         case UP: return net.minecraft.core.Direction.UP;
         case NORTH: return net.minecraft.core.Direction.NORTH;
         case SOUTH: return net.minecraft.core.Direction.SOUTH;
         case WEST: return net.minecraft.core.Direction.WEST;
         case EAST: return net.minecraft.core.Direction.EAST;
         default: return net.minecraft.core.Direction.DOWN;
      }
   }

   public static ForgeDirection fromVanilla(net.minecraft.core.Direction dir) {
      switch (dir) {
         case DOWN: return DOWN;
         case UP: return UP;
         case NORTH: return NORTH;
         case SOUTH: return SOUTH;
         case WEST: return WEST;
         case EAST: return EAST;
         default: return UNKNOWN;
      }
   }
}
