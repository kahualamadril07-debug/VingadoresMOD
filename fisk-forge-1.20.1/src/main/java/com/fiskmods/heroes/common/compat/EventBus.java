package com.fiskmods.heroes.common.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Espelho fiel de cpw.mods.fml.common.eventhandler.EventBus (1.7.10) — despacha p/ listeners @SubscribeEvent. */
public class EventBus {
   private final List<Object> listeners = new ArrayList<>();

   public void register(Object target) { if (target != null) this.listeners.add(target); }
   public void unregister(Object target) { this.listeners.remove(target); }

   public boolean post(Object event) {
      for (Object listener : new ArrayList<>(this.listeners)) {
         for (Method m : listener.getClass().getMethods()) {
            if (m.isAnnotationPresent(SubscribeEvent.class) && m.getParameterCount() == 1 && m.getParameterTypes()[0].isInstance(event)) {
               try { m.invoke(listener, event); } catch (Exception e) { }
            }
         }
      }
      return event instanceof com.fiskmods.heroes.common.compat.event.PlayerInteractEvent ? ((com.fiskmods.heroes.common.compat.event.PlayerInteractEvent) event).isCanceled() : false;
   }
}
