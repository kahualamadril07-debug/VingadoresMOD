package com.fiskmods.heroes.common;

import com.fiskmods.heroes.util.SaveHelper;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Port fiel de DimensionalCoords (1.7.10): coordenadas x/y/z + dimensao, serializaveis em NBT/ByteBuf.
 * Adaptacao 1.21.1: ChunkCoordinates/BlockPos proprio do mod vira registro de ints (API original preservada).
 */
public class DimensionalCoords implements SaveHelper.ISerializableObject<DimensionalCoords>, Comparable<DimensionalCoords> {
   public int x;
   public int y;
   public int z;
   public int dimension;

   public DimensionalCoords() {
   }

   public DimensionalCoords(int x, int y, int z, int dim) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.dimension = dim;
   }

   public DimensionalCoords(BlockPos pos, int dim) {
      this(pos.getX(), pos.getY(), pos.getZ(), dim);
   }

   public DimensionalCoords(CompoundTag nbt) {
      this(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"), nbt.getInt("dim"));
   }

   public DimensionalCoords(io.netty.buffer.ByteBuf buf) {
      this(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
   }

   public DimensionalCoords(BlockEntity tile) {
      this.set(tile);
   }

   public static DimensionalCoords copy(DimensionalCoords coords) {
      return coords != null ? new DimensionalCoords().set(coords) : null;
   }

   public boolean isZero() {
      return this.x == 0 && this.y == 0 && this.z == 0 && this.dimension == 0;
   }

   public DimensionalCoords set(int x, int y, int z, int dim) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.dimension = dim;
      return this;
   }

   public DimensionalCoords set(BlockEntity tile) {
      return tile.getLevel() != null
         ? this.set(tile.getBlockPos().getX(), tile.getBlockPos().getY(), tile.getBlockPos().getZ(), tile.getLevel().dimension().hashCode())
         : this;
   }

   public DimensionalCoords set(DimensionalCoords coords) {
      return this.set(coords.toArray());
   }

   public DimensionalCoords set(int... args) {
      int[] aint = this.toArray();

      for (int i = 0; i < Math.min(args.length, aint.length); i++) {
         aint[i] = args[i];
      }

      return this.set(aint[0], aint[1], aint[2], aint[3]);
   }

   public int[] toArray() {
      return new int[]{this.x, this.y, this.z, this.dimension};
   }

   public static DimensionalCoords fromArray(int[] aint) {
      int[] aint1 = new int[4];

      for (int i = 0; i < Math.min(aint.length, aint1.length); i++) {
         aint1[i] = aint[i];
      }

      return new DimensionalCoords(aint1[0], aint1[1], aint1[2], aint1[3]);
   }

   public BlockPos toBlockPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.x, this.y, this.z, this.dimension);
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof DimensionalCoords)) {
         return false;
      }

      DimensionalCoords coords = (DimensionalCoords)obj;
      return this.x == coords.x && this.y == coords.y && this.z == coords.z && this.dimension == coords.dimension;
   }

   @Override
   public String toString() {
      return "Pos{x=" + this.x + ", y=" + this.y + ", z=" + this.z + ", dim=" + this.dimension + "}";
   }

   @Override
   public int compareTo(DimensionalCoords coords) {
      return this.dimension == coords.dimension
         ? (this.y == coords.y ? (this.z == coords.z ? this.x - coords.x : this.z - coords.z) : this.y - coords.y)
         : this.dimension - coords.dimension;
   }

   @Override
   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("x", this.x);
      nbt.putInt("y", this.y);
      nbt.putInt("z", this.z);
      nbt.putInt("dim", this.dimension);
      return nbt;
   }

   @Override
   public void toBytes(io.netty.buffer.ByteBuf buf) {
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.dimension);
   }
}
