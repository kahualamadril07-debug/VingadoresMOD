package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.proxy.ClientProxy;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

@SideOnly(Side.CLIENT)
public class GuiOverlayFT extends Gui {
   private final Minecraft mc = Minecraft.func_71410_x();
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
         && this.mc.field_71441_e != null
         && this.mc.field_71439_g != null
         && !this.mc.func_147113_T()
         && this.mc.field_71462_r != GuiSelectWeapon.INSTANCE) {
         GuiSelectWeapon.INSTANCE.func_73876_c();
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onRenderGameOverlayPre(Pre event) {
      if (event.type == ElementType.ALL && FTHelper.isGameInProgress(this.mc.field_71441_e)) {
         this.prevTooltip = this.mc.field_71474_y.field_92117_D;
         this.mc.field_71474_y.field_92117_D = false;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
   public void onRenderGameOverlayPost(Post event) {
      if (event.type == ElementType.ALL) {
         if (this.prevTooltip != null) {
            this.mc.field_71474_y.field_92117_D = this.prevTooltip;
            this.prevTooltip = null;
         }

         if (this.mc.field_71462_r != GuiSelectWeapon.INSTANCE) {
            GuiSelectWeapon.INSTANCE.func_73863_a(event.mouseX, event.mouseY, event.partialTicks);
         }
      }
   }
}
