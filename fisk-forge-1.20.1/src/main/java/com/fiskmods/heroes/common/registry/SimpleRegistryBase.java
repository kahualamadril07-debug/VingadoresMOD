package com.fiskmods.heroes.common.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Reimplementacao fiel da RegistrySimple do Minecraft 1.7.10 (mapa BiMap).
 * Comportamento identico: putObject/getObject/containsKey/keySet.
 */
public class SimpleRegistryBase<K, V> implements Iterable<V> {
   protected final BiMap<K, V> registryObjects = this.createUnderlyingMap();

   protected BiMap<K, V> createUnderlyingMap() {
      return HashBiMap.create();
   }

   public void putObject(K key, V value) {
      this.registryObjects.put(key, value);
   }

   public V getObject(K key) {
      return this.registryObjects.get(key);
   }

   public boolean containsKey(K key) {
      return this.registryObjects.containsKey(key);
   }

   public Set<K> keySet() {
      return this.registryObjects.keySet();
   }

   public int size() {
      return this.registryObjects.size();
   }

   @Override
   public Iterator<V> iterator() {
      return this.registryObjects.values().iterator();
   }
}
