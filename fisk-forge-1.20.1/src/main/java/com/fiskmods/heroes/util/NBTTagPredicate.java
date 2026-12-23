package com.fiskmods.heroes.util;

import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Port fiel do NBTTagPredicate (1.7.10) para 1.20.1 — mesmas regras,
 * apenas nomes de API NBT atualizados.
 */
@FunctionalInterface
public interface NBTTagPredicate extends Predicate<CompoundTag> {
   NBTTagPredicate ALWAYS_TRUE = t -> true;

   static NBTTagPredicate from(@Nullable CompoundTag nbt) {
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
      switch (tag.getId()) {
         case 1:
            return t -> ((NumericTag)tag).getAsByte() == t.getByte(key);
         case 2:
            return t -> ((NumericTag)tag).getAsShort() == t.getShort(key);
         case 3:
            return t -> ((NumericTag)tag).getAsInt() == t.getInt(key);
         case 4:
            return t -> ((NumericTag)tag).getAsLong() == t.getLong(key);
         case 5:
            return t -> ((NumericTag)tag).getAsFloat() == t.getFloat(key);
         case 6:
            return t -> ((NumericTag)tag).getAsDouble() == t.getDouble(key);
         case 7:
         case 9:
         default:
            return ALWAYS_TRUE;
         case 8:
            return t -> Objects.equals(((StringTag)tag).getAsString(), t.getString(key));
         case 10:
            NBTTagPredicate pred = from((CompoundTag)tag);
            return t -> pred.test(t.getCompound(key));
      }
   }
}
