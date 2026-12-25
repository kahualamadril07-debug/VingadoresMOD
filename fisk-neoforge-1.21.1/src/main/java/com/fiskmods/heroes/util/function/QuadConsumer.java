package com.fiskmods.heroes.util.function;

/** Port fiel de QuadConsumer (1.7.10). */
@FunctionalInterface
public interface QuadConsumer<T, U, V, W> {
   void accept(T t, U u, V v, W w);
}
