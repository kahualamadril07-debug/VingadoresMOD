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

/** Port fiel de KeyPressTentacleJab (1.7.10): golpe de tentáculo (jab/strike). */
public class KeyPressTentacleJab extends KeyPressBase {
   public static final String KEY = "TENTACLE_JAB";
   private final String key;
   private final int type;

   public KeyPressTentacleJab(String key, int type) {
      this.requireModifier(Modifier.TENTACLES);
      this.key = key;
      this.type = type;
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return ModifierTentacles.anyMatch(player, Vars.TENTACLES.get(player), EntityTentacle::isAvailable);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, this.key);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, com.fiskmods.heroes.common.util.Side side) {
      if (side.isServer()) {
         List<EntityTentacle> tentacles = ModifierTentacles.getTentacles(sender, Vars.TENTACLES.get(sender), EntityTentacle::isAvailable);
         if (!tentacles.isEmpty()) {
            Random rand = new Random();
            tentacles.get(rand.nextInt(tentacles.size())).startJab(this.type);
         }
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
