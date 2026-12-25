package com.fiskmods.heroes.util.function;

/** Port fiel de TriConsumer (1.7.10): consumidor de tres argumentos (usado nos listeners de DataVar). */
@FunctionalInterface
public interface TriConsumer<T, U, V> {
   void accept(T var1, U var2, V var3);
}
