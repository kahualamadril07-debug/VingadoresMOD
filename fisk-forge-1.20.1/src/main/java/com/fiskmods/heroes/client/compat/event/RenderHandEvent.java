package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.client.event.RenderHandEvent (1.7.10). */
public class RenderHandEvent extends Event {
   public EnumHand hand;
   public float partialTicks;
   public float swingProgress;
   public float equipProgress;
   public Object itemStack;

   public enum EnumHand { MAIN_HAND, OFF_HAND }
}
