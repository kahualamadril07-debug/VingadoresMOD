package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.client.event.EntityViewRenderEvent (1.7.10). */
public class EntityViewRenderEvent extends Event {
   public Object renderer;
   public Object entity;
   public float partialTicks;

   public static class FogColors extends EntityViewRenderEvent {
      public float red;
      public float green;
      public float blue;
   }
   public static class FogDensity extends EntityViewRenderEvent {
      public float density;
   }
   public static class RenderFogEvent extends EntityViewRenderEvent { }
   public static class CameraSetup extends EntityViewRenderEvent { }
}
