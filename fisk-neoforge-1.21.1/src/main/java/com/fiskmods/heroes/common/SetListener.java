package com.fiskmods.heroes.common;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

/** Port fiel de SetListener (1.7.10): observa mudanças em sets — lógica original integral. */
public class SetListener<T> {
   private Set<T> init;
   private Set<T> watching;

   public SetListener() {
   }

   public void startWatching(Set<T> set) {
      if (this.init == null) {
         this.watching = set;
         this.init = new HashSet<>(set);
      }
   }

   public void reset() {
      this.init = this.watching = null;
   }

   public boolean isOriginal(T value) {
      return this.init != null && this.init.contains(value);
   }

   public boolean hasChanged() {
      return this.init != null && (this.init.size() != this.watching.size() || !this.init.stream().allMatch(this.watching::contains));
   }

   public Stream<T> additions() {
      return this.init == null ? Stream.empty() : this.watching.stream().filter(t -> !this.init.contains(t));
   }

   public Stream<T> removals() {
      return this.init == null ? Stream.empty() : this.init.stream().filter(t -> !this.watching.contains(t));
   }
}
