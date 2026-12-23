package com.fiskmods.heroes.util;

import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.nbt.NBTBase.NBTPrimitive;

@FunctionalInterface
public interface NBTTagPredicate extends Predicate<NBTTagCompound> {
   NBTTagPredicate ALWAYS_TRUE = t -> true;

   static NBTTagPredicate from(@Nullable NBTTagCompound nbt) {
      if (nbt == null) {
         return ALWAYS_TRUE;
      }

      Predicate<NBTTagCompound> pred = t -> t != null;

      for (String key : nbt.func_150296_c()) {
         pred = pred.and(createPredicate(nbt.func_74781_a(key), key));
      }

      return pred::test;
   }

   static Predicate<NBTTagCompound> createPredicate(NBTBase tag, String key) {
      switch (tag.func_74732_a()) {
         case 1:
            return t -> ((NBTPrimitive)tag).func_150290_f() == t.func_74771_c(key);
         case 2:
            return t -> ((NBTPrimitive)tag).func_150289_e() == t.func_74765_d(key);
         case 3:
            return t -> ((NBTPrimitive)tag).func_150287_d() == t.func_74762_e(key);
         case 4:
            return t -> ((NBTPrimitive)tag).func_150291_c() == t.func_74763_f(key);
         case 5:
            return t -> ((NBTPrimitive)tag).func_150288_h() == t.func_74760_g(key);
         case 6:
            return t -> ((NBTPrimitive)tag).func_150286_g() == t.func_74769_h(key);
         case 7:
         case 9:
         default:
            return ALWAYS_TRUE;
         case 8:
            return t -> Objects.equals(((NBTTagString)tag).func_150285_a_(), t.func_74779_i(key));
         case 10:
            NBTTagPredicate pred = from((NBTTagCompound)tag);
            return t -> pred.test(t.func_74775_l(key));
      }
   }
}
