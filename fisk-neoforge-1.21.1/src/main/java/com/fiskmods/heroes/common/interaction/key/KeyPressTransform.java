package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.DataRequest;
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

/** Port fiel de KeyPressTransform (1.7.10): transformação (toggle por keybind do JSON). */
public class KeyPressTransform extends KeyPressBase {
   public KeyPressTransform() {
      this.requireModifier(Modifier.TRANSFORMATION);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return null;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return hero.getEnabledModifiers(player, Modifier.TRANSFORMATION, PowerProperty.IS_TOGGLE.isValue(true))
         .map(t -> hero.getKey(player, t.get(PowerProperty.KEY)))
         .anyMatch(t -> t != null && t.isDown());
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);
         if (hero != null) {
            hero.getEnabledModifiers(sender, Modifier.TRANSFORMATION, PowerProperty.IS_TOGGLE.isValue(true)).forEach(e -> {
               KeyMapping key;
               if (e != null && (key = hero.getKey(sender, e.get(PowerProperty.KEY))) != null && key.isDown()) {
                  DataRequest<Boolean> data = e.get(PowerProperty.TRANSFORMATION).toggle;
                  if (data.hasResult()) {
                     boolean flag = !data.get().get(sender);
                     if (data.get().set(sender, flag).success()) {
                        e.broadcastSoundAtEntity(sender, flag ? SoundTrigger.ENABLE : SoundTrigger.DISABLE);
                        data.get().sync(sender);
                     }
                  }
               }
            });
         }
      }
   }
}
