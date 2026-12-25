package com.fiskmods.heroes.common.registry;

import com.google.common.reflect.TypeToken;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de FiskRegistryEntry (1.7.10): base de toda entrada de registro do mod (DataVar, Modifier, Rule, ...).
 * API original preservada: setRegistryName/getRegistryName/getDomain/getRegistryType.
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
      // 1.21.1: path de ResourceLocation so aceita minusculas; nomes originais camelCase
      // (ex.: freezeGrenade, cooldownTime) sao minusculizados aqui — a chave do mapa
      // de registro permanece o nome original (FiskSimpleRegistry.lookup).
      this.registryName = ResourceLocation.parse(name.toLowerCase(java.util.Locale.ROOT));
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

   public final Class<T> getRegistryType() {
      return (Class<T>)this.token.getRawType();
   }

   public String getName() {
      return this.delegate.name();
   }

   @Override
   public String toString() {
      return this.delegate.name();
   }
}
