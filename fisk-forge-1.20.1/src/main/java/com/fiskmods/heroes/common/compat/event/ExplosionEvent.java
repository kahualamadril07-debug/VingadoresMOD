package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.world.ExplosionEvent (1.7.10). */
public class ExplosionEvent extends Event {
   public Object world;
   public Object explosion;

   @Cancelable
   public static class Start extends ExplosionEvent { }
   public static class Detonate extends ExplosionEvent {
      public java.util.List entityList;
   }
}
