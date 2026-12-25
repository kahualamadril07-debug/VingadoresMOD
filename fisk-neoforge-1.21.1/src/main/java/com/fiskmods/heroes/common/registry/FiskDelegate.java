package com.fiskmods.heroes.common.registry;

import java.util.Objects;

/**
 * Port fiel de FiskDelegate (1.7.10): delegado de registro (RegistryDelegate do Forge -> estrutura propria fiel).
 * API original preservada: get/name/type/setName/changeReference.
 */
public class FiskDelegate<T> {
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
      if (obj instanceof FiskDelegate) {
         FiskDelegate<?> other = (FiskDelegate<?>)obj;
         return Objects.equals(other.name(), this.name);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.name);
   }
}
