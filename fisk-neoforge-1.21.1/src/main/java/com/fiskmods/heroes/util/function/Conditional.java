package com.fiskmods.heroes.util.function;

import java.util.Optional;
import java.util.function.Supplier;

/** Port fiel de Conditional (1.7.10): acao condicional (se carregado / senao) — logica original integral. */
public interface Conditional {
   void ifPresent(Runnable var1, Runnable var2);

   default void ifPresent(Runnable action) {
      this.ifPresent(action, () -> {});
   }

   <T> Optional<T> get(Supplier<T> var1);
}
