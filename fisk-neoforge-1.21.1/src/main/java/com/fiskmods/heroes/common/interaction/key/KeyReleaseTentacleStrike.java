package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyReleaseTentacleStrike (1.7.10): golpe carregado do tentáculo. */
public class KeyReleaseTentacleStrike extends KeyReleaseBase {
   public static final String KEY = "TENTACLE_STRIKE";

   public KeyReleaseTentacleStrike() {
      this.requireModifier(Modifier.TENTACLES);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.TENTACLES.get(player) != null;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "TENTACLE_STRIKE");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, com.fiskmods.heroes.common.util.Side side) {
      if (side.isServer()) {
         ModifierTentacles.forEach(sender, Vars.TENTACLES.get(sender), EntityTentacle::isStriking, EntityTentacle::finishStrike);
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
