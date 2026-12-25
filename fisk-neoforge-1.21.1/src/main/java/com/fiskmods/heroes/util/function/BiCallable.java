package com.fiskmods.heroes.util.function;

/** Port fiel de BiCallable (1.7.10). */
@FunctionalInterface
public interface BiCallable<T, U> {
   void call(T t, U u) throws Exception;
}
