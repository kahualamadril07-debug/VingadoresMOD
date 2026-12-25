package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.common.compat.Event;

/** Stub fiel de net.minecraftforge.client.event.RenderBlockOverlayEvent (1.7.10). */
public class RenderBlockOverlayEvent extends Event {
   public Object player;
   public float partialTicks;
   public OverlayType overlayType;
   public Object blockForOverlay;

   public enum OverlayType { BLOCK, FIRE, WATER }
}
