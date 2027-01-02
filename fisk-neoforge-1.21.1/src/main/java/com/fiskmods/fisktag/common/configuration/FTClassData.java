package com.fiskmods.fisktag.common.configuration;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;

/** Port fiel de FTClassData (fisktag 1.7.10): selecao de classe do jogador (indice + alts).
 *  NOTA (1.21.1): NBTTagCompound.func_74771_c/func_74759_k viram getByte/getIntArray. */
public class FTClassData {
   private int index;
   private int[] altIndices = new int[0];

   public FTClassData() {
   }

   public void copyFrom(FTClassData other) {
      this.index = other.index;
      this.altIndices = (int[]) other.altIndices.clone();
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

   public void readFromNBT(CompoundTag nbt) {
      this.index = nbt.getByte("Class") & 255;
      this.altIndices = nbt.getIntArray("ClassAlts");
   }

   public void writeToNBT(CompoundTag nbt) {
      nbt.putByte("Class", (byte) this.index);
      nbt.putIntArray("ClassAlts", this.altIndices);
   }
}
