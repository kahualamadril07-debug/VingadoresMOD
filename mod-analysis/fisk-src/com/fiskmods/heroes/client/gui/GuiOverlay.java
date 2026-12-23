package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.client.hud.HudElementChronosScope;
import com.fiskmods.heroes.client.hud.HudElementEnergyCharge;
import com.fiskmods.heroes.client.hud.HudElementFlashbang;
import com.fiskmods.heroes.client.hud.HudElementGunAmmo;
import com.fiskmods.heroes.client.hud.HudElementGunCrosshair;
import com.fiskmods.heroes.client.hud.HudElementHotbar;
import com.fiskmods.heroes.client.hud.HudElementKeybinds;
import com.fiskmods.heroes.client.hud.HudElementObjective;
import com.fiskmods.heroes.client.hud.HudElementPowerCircle;
import com.fiskmods.heroes.client.hud.HudElementPowerDial;
import com.fiskmods.heroes.client.hud.HudElementPowerIcons;
import com.fiskmods.heroes.client.hud.HudElementQuiver;
import com.fiskmods.heroes.client.hud.HudElementShieldIndicator;
import com.fiskmods.heroes.client.hud.HudElementSpeedBars;
import com.fiskmods.heroes.client.hud.HudElementSpellSequence;
import com.fiskmods.heroes.client.hud.HudElementStatusEffects;
import com.fiskmods.heroes.client.hud.HudElementTreadmill;
import com.fiskmods.heroes.client.hud.HudElementUtilityBelt;
import com.fiskmods.heroes.client.hud.HudLayout;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;

public class GuiOverlay extends HudLayout {
   public static HudElementObjective hudObjective;

   public GuiOverlay() {
      this.add(new HudElementFlashbang(this.mc));
      this.add(new HudElementChronosScope(this.mc));
      this.add(new HudElementHotbar(this.mc));
      this.add(new HudElementTreadmill(this.mc));
      this.add(new HudElementQuiver(this.mc));
      this.add(new HudElementEnergyCharge(this.mc));
      this.add(new HudElementSpellSequence(this.mc));
      this.add(new HudElementUtilityBelt(this.mc));
      this.add(new HudElementPowerCircle(this.mc));
      this.add(new HudElementPowerDial(this.mc));
      this.add(new HudElementShieldIndicator(this.mc));
      this.add(new HudElementGunCrosshair(this.mc));
      this.add(new HudElementGunAmmo(this.mc));
      this.add(new HudElementKeybinds(this.mc));
      this.add(new HudElementPowerIcons(this.mc));
      this.add(new HudElementSpeedBars(this.mc));
      this.add(new HudElementStatusEffects(this.mc));
      this.add(hudObjective = new HudElementObjective(this.mc));
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   @Override
   public void onRenderGameOverlayPost(Post event) {
      super.onRenderGameOverlayPost(event);
      if (event.type == ElementType.ALL && this.mc.field_71462_r != GuiEquipmentMenu.INSTANCE) {
         GuiEquipmentMenu.INSTANCE.func_73863_a(event.mouseX, event.mouseY, event.partialTicks);
      }
   }

   @SubscribeEvent
   @Override
   public void onClientTick(ClientTickEvent event) {
      super.onClientTick(event);
      if (event.phase == Phase.START
         && this.mc.field_71441_e != null
         && this.mc.field_71439_g != null
         && !this.mc.func_147113_T()
         && this.mc.field_71462_r != GuiEquipmentMenu.INSTANCE) {
         GuiEquipmentMenu.INSTANCE.func_73876_c();
      }
   }
}
