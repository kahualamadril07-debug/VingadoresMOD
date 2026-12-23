package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressChargedBeam extends KeyPressBase {
   public KeyPressChargedBeam() {
      this.requireModifier(Modifier.CHARGED_BEAM);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return (
            Vars.BEAM_CHARGING.get(player) && hero.getEnabledModifier(player, Modifier.CHARGED_BEAM, PowerProperty.IS_TOGGLE.isValue(true)) != null
               || !Vars.BEAM_CHARGING.get(player) && Vars.BEAM_CHARGE.get(player) == 0.0F
         )
         && super.clientRequirements(player, hero, info);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "CHARGED_BEAM");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);
         if (hero != null && hero.getEnabledModifier(sender, Modifier.CHARGED_BEAM, PowerProperty.IS_TOGGLE.isValue(true)) != null) {
            Vars.BEAM_CHARGING.set(sender, !Vars.BEAM_CHARGING.get(sender)).sync();
         } else {
            Vars.BEAM_CHARGING.set(sender, true).sync();
         }
      }
   }
}
