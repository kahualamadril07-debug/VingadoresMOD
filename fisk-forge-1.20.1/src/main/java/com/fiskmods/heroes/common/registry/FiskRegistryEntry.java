package com.fiskmods.heroes.common.registry;

import com.google.common.reflect.TypeToken;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel do FiskRegistryEntry (1.7.10) para 1.20.1.
 */
public class FiskRegistryEntry<T> {
   public final FiskDelegate<T> delegate = new FiskDelegate<>((T)this, (Class<T>)this.getClass());
   private ResourceLocation registryName = null;
   private TypeToken<T> token = new TypeToken<T>(this.getClass()) {};

   public FiskRegistryEntry() {
   }

   public final T setRegistryName(String name) {
      if (this.getRegistryName() != null && !this.getRegistryName().toString().equals(name)) {
         throw new IllegalStateException("Attempted to set registry name with existing registry name! New: " + name + " Old: " + this.getRegistryName());
      }

      this.delegate.setName(name);
      this.registryName = new ResourceLocation(name);
      return (T)this;
   }

   public final T setRegistryName(ResourceLocation name) {
      return this.setRegistryName(name.toString());
   }

   public final T setRegistryName(String domain, String name) {
      return this.setRegistryName(domain + ":" + name);
   }

   public final ResourceLocation getRegistryName() {
      return this.registryName;
   }

   public final String getDomain() {
      return this.registryName.getNamespace();
   }

   @SuppressWarnings("unchecked")
   public final Class<T> getRegistryType() {
      return (Class<T>)this.token.getRawType();
   }

   @Override
   public String toString() {
      return this.delegate.name();
   }
}
