package com.fiskmods.heroes.util;

import java.util.function.Predicate;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Port fiel de NBTTagPredicate (1.7.10): predicado de correspondência NBT parcial (receitas/fabricator) —
 * lógica original integral (todos os tipos de tag).
 */
@FunctionalInterface
public interface NBTTagPredicate extends Predicate<CompoundTag> {
   NBTTagPredicate ALWAYS_TRUE = t -> true;

   static NBTTagPredicate from(CompoundTag nbt) {
      if (nbt == null) {
         return ALWAYS_TRUE;
      }

      Predicate<CompoundTag> pred = t -> t != null;

      for (String key : nbt.getAllKeys()) {
         pred = pred.and(createPredicate(nbt.get(key), key));
      }

      return pred::test;
   }

   static Predicate<CompoundTag> createPredicate(Tag tag, String key) {
      if (tag instanceof ByteTag byteTag) {
         return t -> byteTag.getAsByte() == t.getByte(key);
      } else if (tag instanceof ShortTag shortTag) {
         return t -> shortTag.getAsShort() == t.getShort(key);
      } else if (tag instanceof IntTag intTag) {
         return t -> intTag.getAsInt() == t.getInt(key);
      } else if (tag instanceof LongTag longTag) {
         return t -> longTag.getAsLong() == t.getLong(key);
      } else if (tag instanceof FloatTag floatTag) {
         return t -> floatTag.getAsFloat() == t.getFloat(key);
      } else if (tag instanceof DoubleTag doubleTag) {
         return t -> doubleTag.getAsDouble() == t.getDouble(key);
      } else if (tag instanceof StringTag stringTag) {
         return t -> stringTag.getAsString().equals(t.getString(key));
      } else if (tag instanceof CompoundTag) {
         CompoundTag compound = (CompoundTag)tag;
         return t -> from(compound).test(t.getCompound(key));
      } else {
         return t -> tag.equals(t.get(key));
      }
   }
}
