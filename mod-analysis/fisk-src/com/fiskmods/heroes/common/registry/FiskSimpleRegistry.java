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
import net.minecraft.util.RegistrySimple;

public class FiskSimpleRegistry<T extends FiskRegistryEntry<T>> extends RegistrySimple implements Iterable<T> {
   protected final Map nameLookup = ((BiMap)this.field_82596_a).inverse();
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
      super.func_82595_a(key, value);
   }

   public void func_82595_a(Object key, Object value) {
      this.putObject(String.valueOf(key), (T)value);
   }

   protected Map func_148740_a() {
      return HashBiMap.create();
   }

   public T getObject(String key) {
      return this.castDefault((T)super.func_82594_a(this.namespace(key)));
   }

   public String getNameForObject(T value) {
      return (String)this.nameLookup.get(value);
   }

   public boolean containsKey(String key) {
      return super.func_148741_d(this.namespace(key));
   }

   @Override
   public Iterator<T> iterator() {
      return this.field_82596_a.values().iterator();
   }

   protected String namespace(String key) {
      return key != null && key.indexOf(58) == -1 ? this.defaultDomain + ":" + key : key;
   }

   public boolean func_148741_d(Object key) {
      return this.containsKey(String.valueOf(key));
   }

   public boolean containsValue(T value) {
      return this.field_82596_a.values().contains(value);
   }

   public T getObject(Object key) {
      return this.getObject((String)key);
   }

   public Set<String> func_148742_b() {
      return super.func_148742_b();
   }

   public ImmutableSet<T> getValues() {
      return ImmutableSet.copyOf(this.field_82596_a.values());
   }

   public Set<String> getKeys(Predicate<T> p) {
      return this.field_82596_a.entrySet().stream().filter(e -> p.test((T)e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
   }

   public T castDefault(T value) {
      return value == null ? this.getDefaultValue() : value;
   }
}
