package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledPredicate<T, E extends Exception> {
   boolean test(T t) throws E;
}
