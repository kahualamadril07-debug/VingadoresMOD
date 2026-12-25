package com.fiskmods.heroes.util.function;

/** Port fiel de TriFunction (1.7.10). */
@FunctionalInterface
public interface TriFunction<T, U, V, R> {
   R apply(T var1, U var2, V var3);
}
