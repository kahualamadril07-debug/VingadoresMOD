package com.fiskmods.heroes.common.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Fiel a net.minecraft.util.RegistrySimple (1.7.10) — API de dicionario nome->objeto. */
public class RegistrySimple {
   protected final Map<Object, Object> registryObjects = new HashMap<>();
   protected final Map<Object, Object> inverseObjectRegistry = new HashMap<>();

   public void putObject(Object key, Object value) {
      this.registryObjects.put(key, value);
      this.inverseObjectRegistry.put(value, key);
   }

   public Object getObject(Object key) {
      return this.registryObjects.get(key);
   }

   public boolean containsKey(Object key) {
      return this.registryObjects.containsKey(key);
   }

   public boolean containsValue(Object value) {
      return this.inverseObjectRegistry.containsKey(value);
   }

   public Collection<Object> getKeys() {
      return new ArrayList<>(this.registryObjects.keySet());
   }
}
