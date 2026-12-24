package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import com.fiskmods.heroes.common.compat.EventPriority;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.ClientTickEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.Post;
import com.fiskmods.heroes.client.compat.event.RenderGameOverlayEvent.Pre;

@SideOnly(Side.CLIENT)
public class GuiOverlayFT extends Gui {
   private final Minecraft mc = Minecraft.getInstance();
   public final HudElementDeathMessages hudDeathMessages;
   public final HudElementAlerts hudAlerts;
   public final HudElementRoundAnnouncement hudRoundAnnouncement;
   public final HudElementTutorial hudTutorial;
   public final HudElementMessages hudMessages;
   public final HudElementScoreEvent hudScoreEvent;
   public final HudElementScoreboard hudScoreboard;
   public final HudElementExperienceBar hudXpBar;
   private Boolean prevTooltip;

   public GuiOverlayFT() {
      ClientProxy.guiOverlay.add(new HudElementWeaponOverlay(this.mc));
      ClientProxy.guiOverlay.add(this.hudDeathMessages = new HudElementDeathMessages(this.mc));
      ClientProxy.guiOverlay.add(new HudElementControlPoint(this.mc));
      ClientProxy.guiOverlay.add(this.hudAlerts = new HudElementAlerts(this.mc));
      ClientProxy.guiOverlay.add(this.hudMessages = new HudElementMessages(this.mc));
      ClientProxy.guiOverlay.add(this.hudScoreEvent = new HudElementScoreEvent(this.mc));
      ClientProxy.guiOverlay.add(this.hudXpBar = new HudElementExperienceBar(this.mc));
      ClientProxy.guiOverlay.add(this.hudRoundAnnouncement = new HudElementRoundAnnouncement(this.mc));
      ClientProxy.guiOverlay.add(this.hudTutorial = new HudElementTutorial(this.mc));
      ClientProxy.guiOverlay.add(new HudElementMatchInfo(this.mc));
      ClientProxy.guiOverlay.add(new HudElementAmmo(this.mc));
      ClientProxy.guiOverlay.add(new HudElementAbility(this.mc));
      ClientProxy.guiOverlay.add(new HudElementHealth(this.mc));
      ClientProxy.guiOverlay.add(this.hudScoreboard = new HudElementScoreboard(this.mc));
   }

   public void addMessage(int slot, String s, int ticks) {
      this.hudMessages.addMessage(slot, s, ticks);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.START
         && this.mc.theWorld != null
         && this.mc.player != null
         && !this.mc.isGamePaused()
         && this.mc.currentScreen != GuiSelectWeapon.INSTANCE) {
         GuiSelectWeapon.INSTANCE.tick();
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderGameOverlayPre(Pre event) {
      if (event.type == ElementType.ALL && FTHelper.isGameInProgress(this.mc.theWorld)) {
         this.prevTooltip = this.mc.gameSettings.heldItemTooltips;
         this.mc.gameSettings.heldItemTooltips = false;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public void onRenderGameOverlayPost(Post event) {
      if (event.type == ElementType.ALL) {
         if (this.prevTooltip != null) {
            this.mc.gameSettings.heldItemTooltips = this.prevTooltip;
            this.prevTooltip = null;
         }

         if (this.mc.currentScreen != GuiSelectWeapon.INSTANCE) {
            GuiSelectWeapon.INSTANCE.render(event.mouseX, event.mouseY, event.partialTicks);
         }
      }
   }
}
