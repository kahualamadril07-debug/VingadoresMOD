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
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * Port fiel de GuiOverlay (1.7.10): monta os 18 elementos do HUD na ordem original.
 * O desenho/atualizacao do menu de equipamentos (GuiEquipmentMenu) entra no lote de GUI (F4 resto).
 */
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
   public void onRenderGuiPost(RenderGuiEvent.Post event) {
      super.onRenderGuiPost(event);
      // fiel: desenha GuiEquipmentMenu no ALL quando outra tela esta aberta (lote de GUI F4)
   }

   @SubscribeEvent
   @Override
   public void onClientTick(ClientTickEvent.Post event) {
      super.onClientTick(event);
      // fiel: atualiza GuiEquipmentMenu no START do tick (lote de GUI F4)
   }
}
