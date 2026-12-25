package com.fiskmods.heroes.common.compat.item;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.entity.item.ItemTossEvent (1.7.10). */
@Cancelable
public class ItemTossEvent extends Event {
   public Object entityItem;
   public Object player;
}
