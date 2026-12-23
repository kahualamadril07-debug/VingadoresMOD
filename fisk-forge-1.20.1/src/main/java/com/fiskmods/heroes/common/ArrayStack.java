package com.fiskmods.heroes.common;

import java.util.function.IntFunction;
import java.util.function.Supplier;

public class ArrayStack<T> {
   private T[] array;
   private int index = -1;
   private final Supplier<T> supplier;
   private final IntFunction<T[]> constructor;

   public ArrayStack(Supplier<T> s, IntFunction<T[]> c, int size) {
      this.supplier = s;
      this.constructor = c;
      this.grow(size);
   }

   public ArrayStack<T> grow(int to) {
      this.array = (T[])((Object[])this.constructor.apply(to));

      for (int i = 0; i < to; i++) {
         this.array[i] = this.supplier.get();
      }

      return this;
   }

   public T push() {
      if (this.index + 1 < this.array.length) {
         return this.array[++this.index];
      }

      this.grow(this.array.length + 1);
      return this.push();
   }

   public T pop() {
      if (this.index < 0) {
         throw new StackUnderflowError(String.valueOf(this.index));
      } else {
         return this.array[--this.index + 1];
      }
   }

   public T get() {
      return this.array[this.index];
   }
}
