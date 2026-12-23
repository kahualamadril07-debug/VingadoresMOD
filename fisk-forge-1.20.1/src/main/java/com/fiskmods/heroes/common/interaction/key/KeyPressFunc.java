package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.MessageKeyFuncPress;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

public class KeyPressFunc extends KeyPressBase {
   public KeyPressFunc() {
      this.setPredicate((e, h) -> h != null && !h.getKeyBindFuncs().isEmpty());
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      for (Entry<String, Predicate<Player>> e : hero.getKeyBindFuncs().entrySet()) {
         KeyBinding key;
         if ((key = hero.getKey(player, e.getKey())) != null && key.getIsKeyPressed()) {
            return true;
         }
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(Player player, Hero hero) {
      return null;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);

         for (Entry<String, Predicate<Player>> e : hero.getKeyBindFuncs().entrySet()) {
            KeyBinding key;
            if ((key = hero.getKey(sender, e.getKey())) != null && key.getIsKeyPressed() && e.getValue().test(sender)) {
               SHNetworkManager.wrapper.sendToServer(new MessageKeyFuncPress(sender, e.getKey()));
            }
         }
      }
   }
}
