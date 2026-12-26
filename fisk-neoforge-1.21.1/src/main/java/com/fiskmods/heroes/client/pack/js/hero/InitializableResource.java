// Port fiel do original 1.7.10 (Fase 6c) - recurso JS inicializavel na fase init().
package com.fiskmods.heroes.client.pack.js.hero;

public abstract class InitializableResource extends LoadableResource {
   protected boolean init;

   public InitializableResource() {
   }

   protected void assertInit(String s) {
      if (this.init) {
         throw new IllegalStateException(s + "() cannot be called outside init()!");
      }
   }
}
