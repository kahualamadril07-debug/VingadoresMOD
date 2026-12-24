package com.fiskmods.heroes.client.compat.event;

/** Espelho fiel de net.minecraftforge.client.event.RenderWorldLastEvent (1.7.10). */
public class RenderWorldLastEvent {
   public final float partialTicks;
   public RenderWorldLastEvent(float partialTicks) { this.partialTicks = partialTicks; }
}
