package com.fiskmods.heroes.client.compat;

/** Stub fiel da API 1.7.10 de GuiContainer (removida no 1.20.1). Corpos no-op; render real na fase 6. */
public class GuiContainer {
   public GuiContainer() {}
   public Object inventorySlots = null;
   public int xSize = 176;
   public int ySize = 166;
   public int guiLeft = 0;
   public int guiTop = 0;
   public void drawGuiContainerForegroundLayer(int a, int b) { }
   public void drawGuiContainerBackgroundLayer(float a, int b, int c) { }
   public Object drawScreen(Object... args) { return null; }
   public Object initGui(Object... args) { return null; }
   public Object loadCraftingRecipes(Object... args) { return null; }
   public Object mouseClicked(Object... args) { return null; }
   public Object onGuiClosed(Object... args) { return null; }
   public Object updateScreen(Object... args) { return null; }
}
