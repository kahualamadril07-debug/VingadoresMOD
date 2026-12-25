package com.fiskmods.heroes.client.hud;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

/**
 * Port fiel de HudLayout (1.7.10): lista de elementos do HUD com dispatch
 * pre/post por tipo de overlay, tick e teclado.
 * Adaptacao 1.21.1: RenderGameOverlayEvent/ElementType do Forge viram
 * RenderGuiLayerEvent (HOTBAR/CROSSHAIRS/BOSSHEALTH por nome da camada) +
 * RenderGuiEvent.Post (HELMET desenhado por cima de tudo e ALL); KeyInputEvent
 * vira sondagem por tick (elementos detectam borda internamente, como no original).
 */
public abstract class HudLayout {
   protected Minecraft mc = Minecraft.getInstance();
   private final List<HudElement> elements = new ArrayList<>();

   public HudLayout() {
   }

   public void add(HudElement element) {
      synchronized (this.elements) {
         this.elements.add(element);
      }
   }

   private static HudElement.ElementType layerType(String path, boolean pre) {
      if (path.equals("crosshair")) {
         return pre ? HudElement.ElementType.CROSSHAIRS : null;
      }

      if (path.equals("hotbar")) {
         return HudElement.ElementType.HOTBAR;
      }

      if (!pre && path.contains("boss")) {
         return HudElement.ElementType.BOSSHEALTH;
      }

      return null;
   }

   private int mouseX(GuiGraphics graphics) {
      return (int)(this.mc.mouseHandler.xpos() * graphics.guiWidth() / Math.max(1, this.mc.getWindow().getWidth()));
   }

   private int mouseY(GuiGraphics graphics) {
      return (int)(this.mc.mouseHandler.ypos() * graphics.guiHeight() / Math.max(1, this.mc.getWindow().getHeight()));
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
      HudElement.ElementType type = layerType(event.getName().getPath(), true);
      if (type == null) {
         return;
      }

      // fiel: cancela CROSSHAIRS com a tela do Gameboii aberta (classe chega no lote de GUI)
      if (type == HudElement.ElementType.CROSSHAIRS
         && this.mc.screen != null
         && this.mc.screen.getClass().getSimpleName().equals("GuiGameboii")) {
         event.setCanceled(true);
         return;
      }

      GuiGraphics graphics = event.getGuiGraphics();
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      int mouseX = this.mouseX(graphics);
      int mouseY = this.mouseY(graphics);
      synchronized (this.elements) {
         for (HudElement e : this.elements) {
            e.graphics = graphics;
            if (!e.preRender(type, w, h, mouseX, mouseY, event.getPartialTick().getGameTimeDeltaPartialTick(false))) {
               event.setCanceled(true);
               return;
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderGuiLayerPost(RenderGuiLayerEvent.Post event) {
      HudElement.ElementType type = layerType(event.getName().getPath(), false);
      if (type == null) {
         return;
      }

      GuiGraphics graphics = event.getGuiGraphics();
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      int mouseX = this.mouseX(graphics);
      int mouseY = this.mouseY(graphics);
      synchronized (this.elements) {
         for (HudElement e : this.elements) {
            e.graphics = graphics;
            e.postRender(type, w, h, mouseX, mouseY, event.getPartialTick().getGameTimeDeltaPartialTick(false));
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderGuiPost(RenderGuiEvent.Post event) {
      GuiGraphics graphics = event.getGuiGraphics();
      int w = graphics.guiWidth();
      int h = graphics.guiHeight();
      int mouseX = this.mouseX(graphics);
      int mouseY = this.mouseY(graphics);
      synchronized (this.elements) {
         // fiel: HELMET desenhado por cima dos elementos; ALL por ultimo (objetivo)
         for (HudElement e : this.elements) {
            e.graphics = graphics;
            e.preRender(HudElement.ElementType.HELMET, w, h, mouseX, mouseY, event.getPartialTick().getGameTimeDeltaPartialTick(false));
         }

         for (HudElement e : this.elements) {
            e.graphics = graphics;
            e.postRender(HudElement.ElementType.ALL, w, h, mouseX, mouseY, event.getPartialTick().getGameTimeDeltaPartialTick(false));
         }
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (this.mc.player != null && this.mc.level != null) {
         synchronized (this.elements) {
            this.elements.forEach(HudElement::updateTick);
            if (this.mc.screen == null) {
               this.elements.forEach(HudElement::keyPress);
            }
         }
      }
   }
}
