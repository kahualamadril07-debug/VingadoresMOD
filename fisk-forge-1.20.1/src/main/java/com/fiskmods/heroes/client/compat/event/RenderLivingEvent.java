package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;
import com.fiskmods.heroes.common.compat.Cancelable;

/** Stub fiel de net.minecraftforge.client.event.RenderLivingEvent (1.7.10) — com Specials.Pre/Post. */
public class RenderLivingEvent extends Event {
   public Object renderer;
   public Object entity;
   public double x;
   public double y;
   public double z;

   public static class Pre extends RenderLivingEvent { }
   public static class Post extends RenderLivingEvent { }

   public static class Specials {
      @Cancelable
      public static class Pre extends RenderLivingEvent { }
      public static class Post extends RenderLivingEvent { }
   }
}
