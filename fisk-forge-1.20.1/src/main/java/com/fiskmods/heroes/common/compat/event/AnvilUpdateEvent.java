package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.AnvilUpdateEvent (1.7.10). */
@Cancelable
public class AnvilUpdateEvent extends Event {
   public Object left;
   public Object right;
   public String name;
   public int cost;
   public Object output;
}
