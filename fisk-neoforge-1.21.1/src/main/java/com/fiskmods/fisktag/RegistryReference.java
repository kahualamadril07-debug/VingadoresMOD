package com.fiskmods.fisktag;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;

/** Port fiel de RegistryReference (fisktag 1.7.10): referencia fraca chave->objeto de registro, com refresh global. */
public class RegistryReference<T> {
   private static final List<RegistryReference<?>> REFERENCES = new ArrayList<>();
   private final Function<String, T> getter;
   private String key;
   private WeakReference<T> value;
   private boolean isTransient;

   private RegistryReference(String key, Function<String, T> getter) {
      this.getter = getter;
      this.key = key;
   }

   public RegistryReference<T> markTransient() {
      this.isTransient = true;
      return this;
   }

   public static <T> RegistryReference<T> of(String key, Function<String, T> getter) {
      RegistryReference<T> ref = new RegistryReference<>(key, getter);
      synchronized (REFERENCES) {
         REFERENCES.add(ref);
         return ref;
      }
   }

   public static <T> RegistryReference<T> of(Function<String, T> getter) {
      return of(null, getter);
   }

   public String getKey() {
      return this.key;
   }

   public void markDirty() {
      this.value = null;
   }

   public void set(String key) {
      this.key = key;
      this.markDirty();
   }

   public void copy(RegistryReference<T> ref) {
      this.set(ref.getKey());
   }

   public boolean isEmpty() {
      return this.key == null;
   }

   @Nullable
   public T get() {
      if (this.isEmpty()) {
         return null;
      }

      if (this.value == null || this.value.get() == null) {
         this.value = new WeakReference<>(this.getter.apply(this.key));
      }

      return this.value.get();
   }

   public Optional<T> optional() {
      return Optional.ofNullable(this.get());
   }

   public <U> Optional<U> map(Function<T, U> func) {
      return this.optional().map(func);
   }

   public void ifPresent(Consumer<T> ifPresent) {
      if (this.get() != null) {
         ifPresent.accept(this.get());
      }
   }

   public <U> U ifPresentOrElse(Function<T, U> ifPresent, Supplier<U> orElse) {
      return this.get() != null ? ifPresent.apply(this.get()) : orElse.get();
   }

   public T orElseGet(Supplier<T> other) {
      return this.get() != null ? this.get() : other.get();
   }

   public T orElse(T other) {
      return this.get() != null ? this.get() : other;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.key, this.isTransient);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj == null) {
         return false;
      }

      if (this.getClass() != obj.getClass()) {
         return false;
      }

      RegistryReference<?> other = (RegistryReference<?>) obj;
      return Objects.equals(this.key, other.key) && this.isTransient == other.isTransient;
   }

   private boolean refresh() {
      if (this.isTransient) {
         return true;
      }

      this.markDirty();
      return false;
   }

   public static void refreshAll() {
      synchronized (REFERENCES) {
         REFERENCES.removeIf(RegistryReference::refresh);
      }
   }
}
