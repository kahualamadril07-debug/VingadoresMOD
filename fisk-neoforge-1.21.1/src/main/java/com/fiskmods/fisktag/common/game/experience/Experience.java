package com.fiskmods.fisktag.common.game.experience;

import io.netty.buffer.ByteBuf;
import net.minecraft.util.Mth;

/** Port fiel de Experience (fisktag 1.7.10): experiencia/nivel do jogador fisktag.
 *  NOTA (1.21.1): MathHelper.func_76128_c (floor) vira Mth.floor. */
public interface Experience {
   int MAX_LEVEL = 85;
   int XP_CAP_BASE = 2000;
   float XP_CAP_EXP = 0.025F;

   int getTotal();

   int getLevel();

   void setTotal(int var1);

   void setLevel(int var1);

   boolean isDirty();

   void markDirty(boolean var1);

   default void fromBytes(ByteBuf buf) {
      this.setLevel(buf.readUnsignedByte());
      this.setTotal(buf.readInt());
   }

   default void toBytes(ByteBuf buf) {
      buf.writeByte(this.getLevel());
      buf.writeInt(this.getTotal());
   }

   default void copyFrom(Experience other) {
      this.setTotal(other.getTotal());
      this.setLevel(other.getLevel());
      this.markDirty(other.isDirty());
   }

   default boolean matches(Experience other) {
      return this.getLevel() == other.getLevel() && this.getTotal() == other.getTotal();
   }

   default boolean hasMoreThan(Experience other) {
      return this.getLevel() > other.getLevel() || this.getLevel() == other.getLevel() && this.getTotal() > other.getTotal();
   }

   default int computeDifference(Experience other) {
      int level0 = this.getLevel();
      int total0 = this.getTotal();
      int level1 = other.getLevel();
      int total1 = other.getTotal();
      if (level0 == level1) {
         return Math.abs(total0 - total1);
      }

      int diff = 0;
      if (level0 < level1) {
         for (int l = level0; l < level1; l++) {
            diff += xpBarCap(l);
         }

         return diff - total0 + total1;
      } else {
         for (int l = level1; l < level0; l++) {
            diff += xpBarCap(l);
         }

         return diff - total1 + total0;
      }
   }

   default void add(int amount) {
      if (amount < 0) {
         this.remove(-amount);
      } else {
         int level = this.getLevel();
         int total = this.getTotal();

         while (level < 85 && amount > 0) {
            int cap = xpBarCap(level);
            if (amount >= cap - total) {
               amount -= cap - total;
               total = 0;
               level++;
            } else {
               total += amount;
               amount = 0;
            }
         }

         this.setTotal(total);
         this.setLevel(level);
      }
   }

   default void remove(int amount) {
      int level = this.getLevel();
      int total = this.getTotal();

      while (level >= 0 && amount > 0) {
         if (amount > total) {
            amount -= total;
            level--;
            total = xpBarCap(level) - 1;
         } else {
            total -= amount;
            amount = 0;
         }
      }

      this.setTotal(total);
      this.setLevel(level);
   }

   static int xpBarCap(int level) {
      return Mth.floor(2000.0 * Math.exp(0.025F * level));
   }
}
