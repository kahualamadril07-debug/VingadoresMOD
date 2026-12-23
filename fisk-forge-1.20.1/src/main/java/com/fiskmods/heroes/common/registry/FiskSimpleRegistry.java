package com.fiskmods.heroes.common.registry;

import com.google.common.collect.ImmutableSet;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Port fiel do FiskSimpleRegistry (1.7.10) para 1.20.1.
 * Mesma API, mesma semantica de namespace e valor padrao.
 */
public class FiskSimpleRegistry<T extends FiskRegistryEntry<T>> extends SimpleRegistryBase<String, T> implements Iterable<T> {
   protected final Map<T, String> nameLookup = super.registryObjects.inverse();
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

   @Override
   public void putObject(String key, T value) {
      key = this.namespace(key);
      if (this.defaultKey != null && key.equals(this.defaultKey)) {
         this.defaultValue = value;
      }

      value.setRegistryName(key);
      super.putObject(key, value);
   }

   @Override
   public T getObject(String key) {
      return this.castDefault(super.getObject(this.namespace(key)));
   }

   public String getNameForObject(T value) {
      return this.nameLookup.get(value);
   }

   @Override
   public boolean containsKey(String key) {
      return super.containsKey(this.namespace(key));
   }

   @Override
   public Iterator<T> iterator() {
      return this.registryObjects.values().iterator();
   }

   protected String namespace(String key) {
      return key != null && key.indexOf(58) == -1 ? this.defaultDomain + ":" + key : key;
   }

   public boolean containsValue(T value) {
      return this.registryObjects.values().contains(value);
   }

   public T getObjectFromKey(Object key) {
      return this.getObject((String)key);
   }

   public Set<String> getKeySet() {
      return super.keySet();
   }

   public ImmutableSet<T> getValues() {
      return ImmutableSet.copyOf(this.registryObjects.values());
   }

   public Set<String> getKeys(Predicate<T> p) {
      return this.registryObjects.entrySet().stream().filter(e -> p.test((T)e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
   }

   public T castDefault(T value) {
      return value == null ? this.getDefaultValue() : value;
   }
}
