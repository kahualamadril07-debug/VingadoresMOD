package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

public class KeyPressTransform extends KeyPressBase {
   public KeyPressTransform() {
      this.requireModifier(Modifier.TRANSFORMATION);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(Player player, Hero hero) {
      return null;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return hero.getEnabledModifiers(player, Modifier.TRANSFORMATION, PowerProperty.IS_TOGGLE.isValue(true))
         .map(t -> hero.getKey(player, t.get(PowerProperty.KEY)))
         .anyMatch(t -> t != null && t.getIsKeyPressed());
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);
         if (hero != null) {
            hero.getEnabledModifiers(sender, Modifier.TRANSFORMATION, PowerProperty.IS_TOGGLE.isValue(true)).forEach(e -> {
               KeyBinding key;
               if (e != null && (key = hero.getKey(sender, e.get(PowerProperty.KEY))) != null && key.getIsKeyPressed()) {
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
