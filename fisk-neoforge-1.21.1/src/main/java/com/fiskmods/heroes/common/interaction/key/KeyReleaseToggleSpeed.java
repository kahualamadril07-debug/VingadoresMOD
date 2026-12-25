package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierSuperSpeed;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyReleaseToggleSpeed (1.7.10): alternar supervelocidade. */
public class KeyReleaseToggleSpeed extends KeyReleaseBase {
   public KeyReleaseToggleSpeed() {
      this.requireModifier(Modifier.SUPER_SPEED);
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      boolean flag = !ModifierSuperSpeed.speedChanged && super.clientRequirements(player, hero, info);
      ModifierSuperSpeed.speedChanged = false;
      return flag;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "SUPER_SPEED");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, com.fiskmods.heroes.common.util.Side side) {
      if (side.isClient()) {
         Vars.SPEEDING.set(sender, !Vars.SPEEDING.get(sender)).sync();
      }
   }
}
