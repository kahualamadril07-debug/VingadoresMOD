package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.util.Side;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressFunc (1.7.10): keybinds "func" definidos por JSON do herói (rede na fase 7). */
public class KeyPressFunc extends KeyPressBase {
   public KeyPressFunc() {
      this.setPredicate((e, h) -> h != null && !h.getKeyBindFuncs().isEmpty());
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      for (Entry<String, Predicate<Player>> e : hero.getKeyBindFuncs().entrySet()) {
         KeyMapping key;
         if ((key = hero.getKey(player, e.getKey())) != null && key.isDown()) {
            return true;
         }
      }

      return false;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return null;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);

         for (Entry<String, Predicate<Player>> e : hero.getKeyBindFuncs().entrySet()) {
            KeyMapping key;
            if ((key = hero.getKey(sender, e.getKey())) != null && key.isDown() && e.getValue().test(sender)) {
               com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToServer(new com.fiskmods.heroes.common.network.MessageKeyFuncPress(sender, e.getKey()));
            }
         }
      }
   }
}
