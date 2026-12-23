package com.fiskmods.heroes.common.registry;

import com.google.common.base.Objects;
import cpw.mods.fml.common.registry.RegistryDelegate;
import cpw.mods.fml.common.registry.RegistryDelegate.Delegate;

public class FiskDelegate<T> implements RegistryDelegate<T> {
   private T referant;
   private String name;
   private final Class<T> type;

   public FiskDelegate(T referant, Class<T> type) {
      this.referant = referant;
      this.type = type;
   }

   public T get() {
      return this.referant;
   }

   public String name() {
      return this.name;
   }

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
      if (obj instanceof Delegate) {
         Delegate<?> other = (Delegate<?>)obj;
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
