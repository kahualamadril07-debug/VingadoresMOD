package com.fiskmods.heroes.common;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.fiskmods.heroes.common.compat.ChunkPosition;

public class DimensionalCoords extends ChunkPosition implements SaveHelper.ISerializableObject<DimensionalCoords> {
   public int dimension;

   public DimensionalCoords() {
   }

   public DimensionalCoords(int x, int y, int z, int dim) {
      super(x, y, z);
      this.dimension = dim;
   }

   public DimensionalCoords(ChunkPosition coords, int dim) {
      super(coords);
      this.dimension = dim;
   }

   public DimensionalCoords(CompoundTag nbt) {
      this(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"), nbt.getInt("dim"));
   }

   public DimensionalCoords(ByteBuf buf) {
      this(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
   }

   public DimensionalCoords(BlockEntity tile) {
      this.set(tile);
   }

   public static DimensionalCoords copy(DimensionalCoords coords) {
      return coords != null ? new DimensionalCoords().set(coords) : null;
   }

   public boolean isZero() {
      return this.getX() == 0 && this.getY() == 0 && this.getZ() == 0 && this.dimension == 0;
   }

   public DimensionalCoords set(int x, int y, int z, int dim) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      this.dimension = dim;
      return this;
   }

   public DimensionalCoords set(BlockEntity tile) {
      return tile.getWorld() != null
         ? this.set(tile.x, tile.y, tile.z, tile.getWorld().provider.dimensionId)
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
      return new int[]{this.getX(), this.getY(), this.getZ(), this.dimension};
   }

   public static DimensionalCoords fromArray(int[] aint) {
      int[] aint1 = new int[4];

      for (int i = 0; i < Math.min(aint.length, aint1.length); i++) {
         aint1[i] = aint[i];
      }

      return new DimensionalCoords(aint1[0], aint1[1], aint1[2], aint1[3]);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.getX(), this.getY(), this.getZ(), this.dimension);
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof DimensionalCoords)) {
         return false;
      }

      DimensionalCoords coords = (DimensionalCoords)obj;
      return this.getX() == coords.getX()
         && this.getY() == coords.getY()
         && this.getZ() == coords.getZ()
         && this.dimension == coords.dimension;
   }

   @Override
   public String toString() {
      return "Pos{x=" + this.getX() + ", y=" + this.getY() + ", z=" + this.getZ() + ", dim=" + this.dimension + "}";
   }

   public int compareTo(Object obj) {
      return this.compareTo((DimensionalCoords)obj);
   }

   public int compareTo(DimensionalCoords coords) {
      return this.dimension == coords.dimension
         ? (
            this.getY() == coords.getY()
               ? (this.getZ() == coords.getZ() ? this.getX() - coords.getX() : this.getZ() - coords.getZ())
               : this.getY() - coords.getY()
         )
         : this.dimension - coords.dimension;
   }

   public CompoundTag save() {
      CompoundTag nbt = new CompoundTag();
      nbt.putInt("x", this.getX());
      nbt.putInt("y", this.getY());
      nbt.putInt("z", this.getZ());
      nbt.putInt("dim", this.dimension);
      return nbt;
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.getX());
      buf.writeInt(this.getY());
      buf.writeInt(this.getZ());
      buf.writeInt(this.dimension);
   }
}
