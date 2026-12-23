package com.fiskmods.heroes.common;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public class DuplicateTrackingHashSet<T> extends HashSet<T> {
   private final Set<T> duplicates = new HashSet<>();

   public DuplicateTrackingHashSet() {
   }

   public Set<T> getDuplicates() {
      return this.duplicates;
   }

   @Override
   public boolean add(T e) {
      if (super.add(e)) {
         return true;
      }

      this.duplicates.add(e);
      return false;
   }

   @Override
   public boolean addAll(Collection<? extends T> c) {
      c.stream().filter(this::contains).forEach(this.duplicates::add);
      return super.addAll(c);
   }

   @Override
   public boolean remove(Object o) {
      if (super.remove(o)) {
         this.duplicates.remove(o);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean removeAll(Collection<?> arg0) {
      this.duplicates.removeAll(arg0);
      return super.removeAll(arg0);
   }

   @Override
   public boolean removeIf(Predicate<? super T> filter) {
      this.duplicates.removeIf(filter);
      return super.removeIf(filter);
   }

   @Override
   public void clear() {
      this.duplicates.clear();
      super.clear();
   }
}
