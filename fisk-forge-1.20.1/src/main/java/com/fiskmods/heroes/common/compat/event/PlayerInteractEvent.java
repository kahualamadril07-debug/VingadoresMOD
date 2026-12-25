package com.fiskmods.heroes.common.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.event.entity.player.PlayerInteractEvent (1.7.10). */
public class PlayerInteractEvent extends Event {
   public Object player;
   public Object action;
   public Object pos;
   public Object face;
   public Object world;

   public enum Action { RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK, LEFT_CLICK_BLOCK }
}
