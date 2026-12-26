// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii;

import com.fiskmods.gameboii.resource.GameResourceLoader;
import com.fiskmods.gameboii.resource.IResourceListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class Cartridge {
   private static final Map<String, Cartridge> REGISTRY = new HashMap<>();
   public final String id;
   private final Supplier<?> supplier;
   final List<IResourceListener> listeners = new ArrayList<>();
   final Map<Integer, Runnable> triggers = new HashMap<>();

   public Cartridge(String id, Supplier<?> supplier) {
      this.id = id;
      this.supplier = supplier;
   }

   void init() {
      IGame game = this.get();
      game.register(this.listeners::add);
   }

   public void reloadResources() {
      GameResourceLoader loader = new GameResourceLoader(this, Engine.system());
      this.listeners.forEach(t -> t.load(loader));
   }

   public IGame get() {
      return (IGame)this.supplier.get();
   }

   public void registerTrigger(int id, Runnable trigger) {
      this.triggers.put(id, trigger);
   }

   public void trigger(int id) {
      Runnable trigger = this.triggers.get(id);
      if (trigger != null) {
         trigger.run();
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.id);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Cartridge cartridge = (Cartridge)o;
         return this.id.equals(cartridge.id);
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "Cartridge[" + this.id + "]";
   }

   public static void register(Cartridge cartridge) {
      if (REGISTRY.containsKey(cartridge.id)) {
         throw new IllegalArgumentException("Gameboii game '" + cartridge.id + "' has already been registered!");
      }

      REGISTRY.put(cartridge.id, cartridge);
   }

   public static Collection<Cartridge> values() {
      return REGISTRY.values();
   }

   public static Cartridge get(String key) {
      return REGISTRY.get(key);
   }
}
