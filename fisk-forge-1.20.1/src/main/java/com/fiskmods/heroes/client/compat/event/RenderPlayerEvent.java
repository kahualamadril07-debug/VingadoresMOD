package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.client.event.RenderPlayerEvent (1.7.10). */
public class RenderPlayerEvent extends Event {
   public Object renderer;
   public Object player;
   public double x;
   public double y;
   public double z;
   public float partialTicks;

   public static class Pre extends RenderPlayerEvent { }
   public static class Post extends RenderPlayerEvent { }
   public static class Specials extends RenderPlayerEvent {
      public static class Pre extends Specials { }
      public static class Post extends Specials { }
   }
}
