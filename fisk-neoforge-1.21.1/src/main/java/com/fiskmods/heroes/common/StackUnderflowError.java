// Port fiel do original 1.7.10 (Fase 6a) - erro de pilha vazia da Matrix.
package com.fiskmods.heroes.common;

public class StackUnderflowError extends Error {
   public StackUnderflowError() {
   }

   public StackUnderflowError(String s) {
      super(s);
   }
}
