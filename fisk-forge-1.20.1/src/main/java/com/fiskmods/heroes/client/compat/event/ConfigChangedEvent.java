package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.fml.client.event.ConfigChangedEvent (1.7.10). */
public class ConfigChangedEvent extends Event {
   public String modID;
   public boolean isReverted;
   public boolean requireWorldRestart;

   public static class OnConfigChangedEvent extends ConfigChangedEvent {
      public String modID;
      public boolean isReverted;
   }
}
