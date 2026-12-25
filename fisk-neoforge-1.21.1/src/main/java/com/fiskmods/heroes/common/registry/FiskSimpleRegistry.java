package com.fiskmods.heroes.common.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Port fiel de FiskSimpleRegistry (1.7.10) para NeoForge 1.21.1.
 * Adaptacao de plataforma: estendia RegistrySimple (removido no 1.21.1) -> BiMap interno com a MESMA API
 * (putObject/getObject/containsKey/registerAll/namespace/...). Comportamento original preservado.
 */
public class FiskSimpleRegistry<T extends FiskRegistryEntry<T>> implements Iterable<T> {
   protected final BiMap<String, T> lookup = HashBiMap.create();
   protected final Map<String, T> nameLookup = this.lookup.inverse();
   private final String defaultDomain;
   private final String defaultKey;
   private T defaultValue;

   public FiskSimpleRegistry(String domain, String key) {
      this.defaultDomain = domain;
      this.defaultKey = this.namespace(key);
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public void registerAll(String domain, Class<?> c, Class<? super T> type) {
      for (Field field : c.getFields()) {
         if (type.isAssignableFrom(field.getType())) {
            try {
               this.putObject(domain + ":" + field.getName().toLowerCase(Locale.ROOT), (T)field.get(null));
            } catch (Exception e) {
               e.printStackTrace();
            }
         }
      }
   }

   public void registerAll(Class<?> c, Class<? super T> type) {
      this.registerAll(this.defaultDomain, c, type);
   }

   public void putObject(String key, T value) {
      key = this.namespace(key);
      if (this.defaultKey != null && key.equals(this.defaultKey)) {
         this.defaultValue = value;
      }

      value.setRegistryName(key);
      this.lookup.put(key, value);
   }

   public T getObject(String key) {
      return this.castDefault(this.lookup.get(this.namespace(key)));
   }

   public String getNameForObject(T value) {
      return (String)this.nameLookup.get(value);
   }

   public boolean containsKey(String key) {
      return this.lookup.containsKey(this.namespace(key));
   }

   @Override
   public Iterator<T> iterator() {
      return this.lookup.values().iterator();
   }

   protected String namespace(String key) {
      return key != null && key.indexOf(':') == -1 ? this.defaultDomain + ":" + key : key;
   }

   public boolean containsValue(T value) {
      return this.lookup.containsValue(value);
   }

   public T getObject(Object key) {
      return this.getObject((String)key);
   }

   public int size() {
      return this.lookup.size();
   }

   public ImmutableSet<T> getValues() {
      return ImmutableSet.copyOf(this.lookup.values());
   }

   public Set<String> getKeys(Predicate<T> p) {
      return this.lookup.entrySet().stream().filter(e -> p.test(e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
   }

   public T castDefault(T value) {
      return value == null ? this.getDefaultValue() : value;
   }
}
