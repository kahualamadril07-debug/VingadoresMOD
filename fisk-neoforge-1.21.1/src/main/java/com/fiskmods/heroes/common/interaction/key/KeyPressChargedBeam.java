package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressChargedBeam (1.7.10): feixe carregado (toggle/hold). */
public class KeyPressChargedBeam extends KeyPressBase {
   public KeyPressChargedBeam() {
      this.requireModifier(Modifier.CHARGED_BEAM);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return (
            Vars.BEAM_CHARGING.get(player) && hero.getEnabledModifier(player, Modifier.CHARGED_BEAM, PowerProperty.IS_TOGGLE.isValue(true)) != null
               || !Vars.BEAM_CHARGING.get(player) && Vars.BEAM_CHARGE.get(player) == 0.0F
         )
         && super.clientRequirements(player, hero, info);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "CHARGED_BEAM");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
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
