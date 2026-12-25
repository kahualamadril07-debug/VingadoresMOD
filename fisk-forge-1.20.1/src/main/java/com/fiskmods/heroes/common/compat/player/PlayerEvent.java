package com.fiskmods.heroes.common.compat.player;

import com.fiskmods.heroes.common.compat.Event;
import net.minecraft.world.entity.player.Player;

/** Stub fiel de cpw.mods.fml.common.gameevent.PlayerEvent (1.7.10). */
public class PlayerEvent extends Event {
   public Player player;

   public static class ItemCraftedEvent extends PlayerEvent {
      public Object crafting;
      public Object item;
   }
   public static class ItemSmeltedEvent extends PlayerEvent {
      public Object smelting;
      public Object item;
   }
   public static class ItemPickupEvent extends PlayerEvent {
      public Object pickup;
   }
   public static class PlayerLoggedInEvent extends PlayerEvent { }
   public static class PlayerLoggedOutEvent extends PlayerEvent { }
   public static class PlayerRespawnEvent extends PlayerEvent { }
   public static class PlayerChangedDimensionEvent extends PlayerEvent {
      public int fromDim;
      public int toDim;
   }
   public static class LoadFromFile extends PlayerEvent { }
   public static class SaveToFile extends PlayerEvent { }
   public static class BreakSpeed extends PlayerEvent {
      public float originalSpeed;
      public float newSpeed;
      public int blockState;
   }
   public static class Clone extends PlayerEvent {
      public Object original;
      public boolean wasDeath;
   }
   public static class StartTracking extends PlayerEvent {
      public Object target;
   }
   public static class StopTracking extends PlayerEvent {
      public Object target;
   }
}
