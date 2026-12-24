package com.fiskmods.heroes.client.compat.event;

import com.fiskmods.heroes.client.compat.GuiScreen;

/** Espelho fiel de net.minecraftforge.client.event.GuiOpenEvent (1.7.10). */
public class GuiOpenEvent {
   public GuiScreen gui;
   public GuiScreen originGui;
   public boolean isCancelable() { return true; }
   public boolean isCanceled() { return false; }
   public void setCanceled(boolean cancel) { }
   public GuiOpenEvent(GuiScreen gui) { this.gui = gui; }
}
