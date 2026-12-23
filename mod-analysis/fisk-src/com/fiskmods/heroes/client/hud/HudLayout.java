package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.gui.GuiGameboii;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public abstract class HudLayout extends Gui {
   protected Minecraft mc = Minecraft.func_71410_x();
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
      if (this.mc.field_71462_r instanceof GuiGameboii && event.type == ElementType.CROSSHAIRS) {
         event.setCanceled(true);
      } else {
         int w = event.resolution.func_78326_a();
         int h = event.resolution.func_78328_b();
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
      int w = event.resolution.func_78326_a();
      int h = event.resolution.func_78328_b();
      synchronized (this.elements) {
         this.elements.forEach(e -> e.postRender(event.type, w, h, event.mouseX, event.mouseY, event.partialTicks));
      }
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && this.mc.field_71439_g != null && this.mc.field_71441_e != null) {
         synchronized (this.elements) {
            this.elements.forEach(HudElement::updateTick);
         }
      }
   }

   @SubscribeEvent
   public void onKeyInput(KeyInputEvent event) {
      if (this.mc.field_71462_r == null && this.mc.field_71439_g != null && this.mc.field_71441_e != null) {
         synchronized (this.elements) {
            this.elements.forEach(HudElement::keyPress);
         }
      }
   }
}
