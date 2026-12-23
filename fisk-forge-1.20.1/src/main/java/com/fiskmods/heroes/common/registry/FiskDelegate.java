package com.fiskmods.heroes.common.registry;

import com.google.common.base.Objects;

/**
 * Port fiel do FiskDelegate (1.7.10) para 1.20.1.
 */
public class FiskDelegate<T> implements FiskRegistryDelegate<T> {
   private T referant;
   private String name;
   private final Class<T> type;

   public FiskDelegate(T referant, Class<T> type) {
      this.referant = referant;
      this.type = type;
   }

   @Override
   public T get() {
      return this.referant;
   }

   @Override
   public String name() {
      return this.name;
   }

   @Override
   public Class<T> type() {
      return this.type;
   }

   void changeReference(T newTarget) {
      this.referant = newTarget;
   }

   void setName(String name) {
      this.name = name;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof FiskRegistryDelegate.Delegate) {
         FiskRegistryDelegate.Delegate<?> other = (FiskRegistryDelegate.Delegate<?>)obj;
         return Objects.equal(other.name(), this.name);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(new Object[]{this.name});
   }
}
