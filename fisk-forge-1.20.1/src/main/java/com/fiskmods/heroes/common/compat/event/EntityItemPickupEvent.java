package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.entity.player.EntityItemPickupEvent (1.7.10). */
@Cancelable
public class EntityItemPickupEvent extends Event {
   public Object entityItem;
   public Object player;
}
