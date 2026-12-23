package com.fiskmods.heroes.common;

import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class BlockPos {
   public final int x;
   public final int y;
   public final int z;

   public BlockPos(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.x, this.y, this.z);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof BlockPos)) {
         return false;
      }

      BlockPos other = (BlockPos)obj;
      return this.x == other.x && this.y == other.y && this.z == other.z;
   }

   public static BlockPos from(MovingObjectPosition mop) {
      return mop.field_72313_a == MovingObjectType.BLOCK ? new BlockPos(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) : null;
   }

   public static BlockPos fromBytes(ByteBuf buf) {
      return buf.readBoolean() ? new BlockPos(buf.readInt(), buf.readInt(), buf.readInt()) : null;
   }

   public static void toBytes(ByteBuf buf, BlockPos pos) {
      buf.writeBoolean(pos != null);
      if (pos != null) {
         buf.writeInt(pos.x);
         buf.writeInt(pos.y);
         buf.writeInt(pos.z);
      }
   }
}
