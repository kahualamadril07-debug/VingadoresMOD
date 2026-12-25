package com.fiskmods.heroes.common;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de BlockPos (1.7.10, com.fiskmods.heroes.common): posição de bloco custom do mod
 * (diferente do BlockPos do Minecraft) — estrutura original integral.
 */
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
      return java.util.Objects.hash(this.x, this.y, this.z);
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

   // fiel: from(MovingObjectPosition) — somente hits em bloco
   public static BlockPos from(HitResult mop) {
      return mop != null && mop.getType() == HitResult.Type.BLOCK ? new BlockPos(((BlockHitResult)mop).getBlockPos().getX(), ((BlockHitResult)mop).getBlockPos().getY(), ((BlockHitResult)mop).getBlockPos().getZ()) : null;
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

   // fiel-adaptado: conversão para o BlockPos do Minecraft (integração 1.21.1)
   public MutableBlockPos toMinecraft() {
      return new MutableBlockPos(this.x, this.y, this.z);
   }

   public static BlockPos of(net.minecraft.core.BlockPos pos) {
      return pos != null ? new BlockPos(pos.getX(), pos.getY(), pos.getZ()) : null;
   }
}
