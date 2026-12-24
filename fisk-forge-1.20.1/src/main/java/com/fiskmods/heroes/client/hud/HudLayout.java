package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.compat.EventPriority;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.InputEvent.KeyInputEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.Post;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.Pre;

public abstract class HudLayout extends Gui {
   protected Minecraft mc = Minecraft.getInstance();
   private final List<HudElement> elements = new ArrayList<>();

   public HudLayout() {
   }

   public void add(HudElement element) {
      synchronized (this.elements) {
         this.elements.add(element);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderGameOverlayPre(Pre event) {
      if (this.mc.currentScreen instanceof GuiGameboii && event.type == ElementType.CROSSHAIRS) {
         event.setCanceled(true);
      } else {
         int w = event.resolution.getScaledWidth();
         int h = event.resolution.getScaledHeight();
         synchronized (this.elements) {
            for (HudElement e : this.elements) {
               if (!e.preRender(event.type, w, h, event.mouseX, event.mouseY, event.partialTicks)) {
                  event.setCanceled(true);
                  return;
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onRenderGameOverlayPost(Post event) {
      int w = event.resolution.getScaledWidth();
      int h = event.resolution.getScaledHeight();
      synchronized (this.elements) {
         this.elements.forEach(e -> e.postRender(event.type, w, h, event.mouseX, event.mouseY, event.partialTicks));
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && this.mc.player != null && this.mc.theWorld != null) {
         synchronized (this.elements) {
            this.elements.forEach(HudElement::tick);
         }
      }
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent event) {
      if (this.mc.currentScreen == null && this.mc.player != null && this.mc.theWorld != null) {
         synchronized (this.elements) {
            this.elements.forEach(HudElement::keyPress);
         }
      }
   }
}
