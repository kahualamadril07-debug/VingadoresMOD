package com.fiskmods.heroes.util.function;

@FunctionalInterface
public interface HandledSupplier<T, E extends Exception> {
   T get() throws E;
}
