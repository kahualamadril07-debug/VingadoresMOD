// Port fiel do original 1.7.10 (Fase 6c) - holder JS de recurso tipado (chave namespaced + valor carregado).
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.mapper.Accessor;

public abstract class ResourceHolder<T> extends InitializableResource {
   @Accessor.Desc("The namespaced path key corresponding to the resource object loaded by this holder.")
   public final String key;
   protected T value;

   public ResourceHolder(String key) {
      this.key = key;
   }
}
