package com.fiskmods.heroes.common.proxy;

/**
 * Port fiel do ClientProxy (1.7.10) para NeoForge 1.21.1.
 * Renderers, keybinds, sons e GUI entram nas fases correspondentes do port.
 */
public class ClientProxy extends CommonProxy {
   // fiel: GuiOverlay do HUD (campo estatico no original; criacao preguiçosa aqui
   // porque a construcao do mod pode preceder Minecraft.getInstance())
   public static com.fiskmods.heroes.client.gui.GuiOverlay guiOverlay;

   public static com.fiskmods.heroes.client.gui.GuiOverlay getGuiOverlay() {
      if (guiOverlay == null) {
         guiOverlay = new com.fiskmods.heroes.client.gui.GuiOverlay();
      }

      return guiOverlay;
   }

   public ClientProxy() {
   }

   @Override
   public void preInit() {
      super.preInit();
   }

   @Override
   public void init() {
      super.init();
   }

   @Override
   public void postInit() {
      super.postInit();
   }
}
