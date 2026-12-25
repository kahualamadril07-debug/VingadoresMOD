package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledConsumer<T, E extends Exception> {
   void accept(T t) throws E;
}
