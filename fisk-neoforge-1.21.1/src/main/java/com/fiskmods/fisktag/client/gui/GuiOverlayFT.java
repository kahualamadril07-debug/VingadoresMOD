package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

/**
 * Port fiel de GuiOverlayFT (fisktag 1.7.10): registra os elementos FT no overlay do
 * HUD e desenha a tela de loadout por cima das camadas.
 * NOTA (1.21.1): no 1.7 os elementos entravam na lista do ClientProxy.guiOverlay e o
 * GuiOverlayFT (extends Gui) tratava tick/tooltip via RenderGameOverlayEvent; aqui os
 * cancelamentos de camadas vanilla (vida/comida/ar/XP do HudElementHealth, lista de
 * jogadores do HudElementScoreboard e tooltip/debug) viram RenderGuiLayerEvent.Pre.
 */
public class GuiOverlayFT {
   private final Minecraft mc = Minecraft.getInstance();
   public final HudElementDeathMessages hudDeathMessages;
   public final HudElementAlerts hudAlerts;
   public final HudElementRoundAnnouncement hudRoundAnnouncement;
   public final HudElementTutorial hudTutorial;
   public final HudElementMessages hudMessages;
   public final HudElementScoreEvent hudScoreEvent;
   public final HudElementScoreboard hudScoreboard;
   public final HudElementExperienceBar hudXpBar;

   public GuiOverlayFT() {
      ClientProxy.getGuiOverlay().add(new HudElementWeaponOverlay(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudDeathMessages = new HudElementDeathMessages(this.mc));
      ClientProxy.getGuiOverlay().add(new HudElementControlPoint(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudAlerts = new HudElementAlerts(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudMessages = new HudElementMessages(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudScoreEvent = new HudElementScoreEvent(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudXpBar = new HudElementExperienceBar(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudRoundAnnouncement = new HudElementRoundAnnouncement(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudTutorial = new HudElementTutorial(this.mc));
      ClientProxy.getGuiOverlay().add(new HudElementMatchInfo(this.mc));
      ClientProxy.getGuiOverlay().add(new HudElementAmmo(this.mc));
      ClientProxy.getGuiOverlay().add(new HudElementAbility(this.mc));
      ClientProxy.getGuiOverlay().add(new HudElementHealth(this.mc));
      ClientProxy.getGuiOverlay().add(this.hudScoreboard = new HudElementScoreboard(this.mc));
   }

   public void addMessage(int slot, String s, int ticks) {
      this.hudMessages.addMessage(slot, s, ticks);
   }

   private int mouseX(GuiGraphics graphics) {
      return (int)(this.mc.mouseHandler.xpos() * graphics.guiWidth() / Math.max(1, this.mc.getWindow().getWidth()));
   }

   private int mouseY(GuiGraphics graphics) {
      return (int)(this.mc.mouseHandler.ypos() * graphics.guiHeight() / Math.max(1, this.mc.getWindow().getHeight()));
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Pre event) {
      if (this.mc.level != null
         && this.mc.player != null
         && !this.mc.isPaused()
         && this.mc.screen != GuiSelectWeapon.INSTANCE) {
         GuiSelectWeapon.INSTANCE.updateScreen();
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderGuiLayerPre(RenderGuiLayerEvent.Pre event) {
      if (this.mc.level == null) {
         return;
      }

      String path = event.getName().getPath();
      // fiel: HudElementHealth (HEALTH/ARMOR/AIR/FOOD/EXPERIENCE) e HudElementScoreboard
      // (PLAYER_LIST) cancelavam as camadas vanilla com a partida ativa.
      if (FTMapData.get(this.mc.level).isActive()
         && (path.equals("player_health") || path.equals("armor_bar") || path.equals("food") || path.equals("air") || path.equals("experience_bar"))) {
         event.setCanceled(true);
         return;
      }

      if (path.equals("player_list") && FTMapData.get(this.mc.level).getActiveSession() != null) {
         event.setCanceled(true);
         return;
      }

      // fiel: Pre/ALL escondia o tooltip/debug com a partida em andamento (prevTooltip)
      if (FTHelper.isGameInProgress(this.mc.level) && (path.equals("item_name") || path.equals("debug"))) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public void onRenderGuiPost(RenderGuiEvent.Post event) {
      if (this.mc.screen != GuiSelectWeapon.INSTANCE) {
         GuiGraphics graphics = event.getGuiGraphics();
         GuiSelectWeapon.INSTANCE.render(graphics, this.mouseX(graphics), this.mouseY(graphics), event.getPartialTick().getGameTimeDeltaPartialTick(false));
      }
   }
}
