package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import java.util.List;
import java.util.Random;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressTentacleGrab (1.7.10): agarrar/soltar com tentáculo. */
public class KeyPressTentacleGrab extends KeyPressBase {
   public static final String KEY = "TENTACLE_GRAB";

   public KeyPressTentacleGrab() {
      this.requireModifier(Modifier.TENTACLES);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.GRAB_ID.get(player) > -1 || ModifierTentacles.anyMatch(player, Vars.TENTACLES.get(player), EntityTentacle::isAvailable);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "TENTACLE_GRAB");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, com.fiskmods.heroes.common.util.Side side) {
      if (side.isServer()) {
         List<Integer> list = Vars.TENTACLES.get(sender);
         if (list != null && !list.isEmpty()) {
            if (Vars.GRAB_ID.get(sender) > -1) {
               ModifierTentacles.forEach(sender, list, t -> t.hookedEntity != null, t -> t.hookWithNotify(null));
            } else {
               List<EntityTentacle> tentacles = ModifierTentacles.getTentacles(sender, list, EntityTentacle::isAvailable);
               if (!tentacles.isEmpty()) {
                  Random rand = new Random();
                  tentacles.get(rand.nextInt(tentacles.size())).startJab(4);
               }
            }
         }
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
