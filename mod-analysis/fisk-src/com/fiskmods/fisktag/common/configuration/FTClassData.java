package com.fiskmods.fisktag.common.configuration;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class FTClassData {
   private int index;
   private int[] altIndices = new int[0];

   public FTClassData() {
   }

   public void copyFrom(FTClassData other) {
      this.index = other.index;
      this.altIndices = (int[])other.altIndices.clone();
   }

   public void set(int index, int altIndex) {
      this.index = index;
      if (index >= this.altIndices.length) {
         int[] aint = this.altIndices;
         this.altIndices = new int[index + 1];
         System.arraycopy(aint, 0, this.altIndices, 0, aint.length);
      }

      this.altIndices[index] = altIndex;
   }

   public int index() {
      return this.index;
   }

   public int altIndex(int index) {
      return index >= 0 && index < this.altIndices.length ? this.altIndices[index] : 0;
   }

   public int altIndex() {
      return this.altIndex(this.index);
   }

   public void fromBytes(ByteBuf buf) {
      this.index = buf.readUnsignedByte();
      this.altIndices = new int[buf.readUnsignedByte()];

      for (int i = 0; i < this.altIndices.length; i++) {
         this.altIndices[i] = buf.readUnsignedByte();
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.index);
      buf.writeByte(this.altIndices.length);

      for (int i : this.altIndices) {
         buf.writeByte(i);
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      this.index = nbt.func_74771_c("Class") & 255;
      this.altIndices = nbt.func_74759_k("ClassAlts");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.func_74774_a("Class", (byte)this.index);
      nbt.func_74783_a("ClassAlts", this.altIndices);
   }
}
