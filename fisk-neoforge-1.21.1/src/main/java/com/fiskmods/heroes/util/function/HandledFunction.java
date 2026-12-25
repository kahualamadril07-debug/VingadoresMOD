package com.fiskmods.heroes.util.function;

/** Port fiel de HandledFunction (1.7.10). */
@FunctionalInterface
public interface HandledFunction<T, R, E extends Throwable> {
   R apply(T t) throws E;
}
