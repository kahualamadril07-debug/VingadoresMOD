package com.fiskmods.heroes.common;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;

public class DimensionalCoords extends ChunkCoordinates implements SaveHelper.ISerializableObject<DimensionalCoords> {
   public int dimension;

   public DimensionalCoords() {
   }

   public DimensionalCoords(int x, int y, int z, int dim) {
      super(x, y, z);
      this.dimension = dim;
   }

   public DimensionalCoords(ChunkCoordinates coords, int dim) {
      super(coords);
      this.dimension = dim;
   }

   public DimensionalCoords(NBTTagCompound nbt) {
      this(nbt.func_74762_e("x"), nbt.func_74762_e("y"), nbt.func_74762_e("z"), nbt.func_74762_e("dim"));
   }

   public DimensionalCoords(ByteBuf buf) {
      this(buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt());
   }

   public DimensionalCoords(TileEntity tile) {
      this.set(tile);
   }

   public static DimensionalCoords copy(DimensionalCoords coords) {
      return coords != null ? new DimensionalCoords().set(coords) : null;
   }

   public boolean isZero() {
      return this.field_71574_a == 0 && this.field_71572_b == 0 && this.field_71573_c == 0 && this.dimension == 0;
   }

   public DimensionalCoords set(int x, int y, int z, int dim) {
      this.field_71574_a = x;
      this.field_71572_b = y;
      this.field_71573_c = z;
      this.dimension = dim;
      return this;
   }

   public DimensionalCoords set(TileEntity tile) {
      return tile.func_145831_w() != null
         ? this.set(tile.field_145851_c, tile.field_145848_d, tile.field_145849_e, tile.func_145831_w().field_73011_w.field_76574_g)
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
      return new int[]{this.field_71574_a, this.field_71572_b, this.field_71573_c, this.dimension};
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
      return Objects.hash(this.field_71574_a, this.field_71572_b, this.field_71573_c, this.dimension);
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof DimensionalCoords)) {
         return false;
      }

      DimensionalCoords coords = (DimensionalCoords)obj;
      return this.field_71574_a == coords.field_71574_a
         && this.field_71572_b == coords.field_71572_b
         && this.field_71573_c == coords.field_71573_c
         && this.dimension == coords.dimension;
   }

   @Override
   public String toString() {
      return "Pos{x=" + this.field_71574_a + ", y=" + this.field_71572_b + ", z=" + this.field_71573_c + ", dim=" + this.dimension + "}";
   }

   public int compareTo(Object obj) {
      return this.compareTo((DimensionalCoords)obj);
   }

   public int compareTo(DimensionalCoords coords) {
      return this.dimension == coords.dimension
         ? (
            this.field_71572_b == coords.field_71572_b
               ? (this.field_71573_c == coords.field_71573_c ? this.field_71574_a - coords.field_71574_a : this.field_71573_c - coords.field_71573_c)
               : this.field_71572_b - coords.field_71572_b
         )
         : this.dimension - coords.dimension;
   }

   public NBTTagCompound writeToNBT() {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.func_74768_a("x", this.field_71574_a);
      nbt.func_74768_a("y", this.field_71572_b);
      nbt.func_74768_a("z", this.field_71573_c);
      nbt.func_74768_a("dim", this.dimension);
      return nbt;
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.field_71574_a);
      buf.writeInt(this.field_71572_b);
      buf.writeInt(this.field_71573_c);
      buf.writeInt(this.dimension);
   }
}
